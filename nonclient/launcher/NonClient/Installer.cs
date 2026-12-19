using System;
using System.Collections.Generic;
using System.IO;
using System.IO.Compression;
using System.Linq;
using System.Reflection;
using System.Text;
using System.Text.RegularExpressions;
using System.Threading;
using System.Threading.Tasks;

namespace NonClient;

internal class Installer
{
	public const string RecommendedVersion = "1.21.11";

	public const string FabricLoader = "0.20.1";

	public const string LauncherName = "NonClient";

	public const string LauncherVersion = "1.0";

	private readonly Config cfg;

	private readonly string gameVersion;

	private IProgress<ProgressInfo> progress;

	public string GameVersion => gameVersion;

	private static HashSet<string> embeddedHud;

	public static bool HasHud(string versionId)
	{
		if (string.IsNullOrEmpty(versionId))
		{
			return false;
		}
		if (embeddedHud == null)
		{
			HashSet<string> set = new HashSet<string>(StringComparer.Ordinal);
			try
			{
				foreach (string name in Assembly.GetExecutingAssembly().GetManifestResourceNames())
				{
					if (name.StartsWith("NonClient.Mod.", StringComparison.Ordinal) && name.EndsWith(".jar", StringComparison.Ordinal))
					{
						set.Add(name.Substring(14, name.Length - 18));
					}
				}
			}
			catch
			{
			}
			embeddedHud = set;
		}
		if (embeddedHud.Contains(versionId))
		{
			return true;
		}
		if (versionId == "1.21")
		{
			return true;
		}
		if (!versionId.StartsWith("1.21.", StringComparison.Ordinal))
		{
			return false;
		}
		string text = versionId.Substring(5);
		if (!int.TryParse(text, out var result))
		{
			return false;
		}
		if (result >= 1 && result <= 11)
		{
			return text == result.ToString();
		}
		return false;
	}

	public static string ModFileNameFor(string versionId)
	{
		return "nonclient-2.0.0+mc" + versionId + ".jar";
	}

	public static string ModResourceNameFor(string versionId)
	{
		return "NonClient.Mod." + versionId + ".jar";
	}

	public Installer(Config c)
	{
		cfg = c;
		string text = ((c != null) ? (c.Version ?? "").Trim() : "");
		gameVersion = (Paths.IsValidVersionId(text) ? text : "1.21.11");
	}

	private void Report(string text, int percent)
	{
		Log.Write(text);
		if (progress != null)
		{
			progress.Report(new ProgressInfo(text, percent));
		}
	}

	public async Task<LaunchPlan> PrepareAsync(IProgress<ProgressInfo> p)
	{
		progress = p;
		Paths.Ensure();
		string versionId = gameVersion;
		Report("Sprawdzanie wersji gry (" + versionId + ")...", 2);
		Dictionary<string, object> version = await GetVersionAsync(versionId);
		Dictionary<string, object> fabric = null;
		if (ShouldTryFabric(version, versionId))
		{
			Report("Sprawdzanie Fabric...", 5);
			fabric = await GetFabricAsync(versionId);
			if (fabric == null)
			{
				Log.Write("Fabric niedostepny dla " + versionId + " - uruchamiam bez Fabric.");
			}
		}
		int javaMajor = RequiredJavaMajor(version);
		Report("Szukanie Java " + javaMajor + "...", 8);
		string java = await EnsureJavaAsync(javaMajor);
		Report("Sprawdzanie pliku gry...", 12);
		string clientJar = await EnsureClientAsync(version, versionId);
		Report("Sprawdzanie bibliotek...", 16);
		List<Lib> libs = new List<Lib>();
		List<Lib> nativeLibs = new List<Lib>();
		bool splitNatives = UsesSplitNatives(version);
		CollectLibraries(version, fabric, splitNatives, libs, nativeLibs);
		await EnsureLibsAsync(libs, nativeLibs, 16, 56);
		Report("Przygotowywanie natives...", 60);
		string nativesDir = Paths.NativesDir(versionId);
		ExtractNatives(nativeLibs, nativesDir);
		Report("Sprawdzanie assetow...", 64);
		AssetsResult assets = await EnsureAssetsAsync(version, 64, 90);
		string modPath = null;
		if (fabric != null && HasHud(versionId))
		{
			Report("Przygotowywanie moda NonClient...", 92);
			modPath = EnsureMod(versionId);
		}
		CleanupOldMods();
		Report("Budowanie komendy...", 96);
		LaunchPlan plan = BuildPlan(version, fabric, versionId, java, nativesDir, clientJar, libs, nativeLibs, assets, modPath);
		Report("Gotowe", 100);
		return plan;
	}

	private static VersionEntry FindVersion(List<VersionEntry> list, string id)
	{
		if (list == null)
		{
			return null;
		}
		foreach (VersionEntry item in list)
		{
			if (item.Id == id)
			{
				return item;
			}
		}
		return null;
	}

	private async Task<Dictionary<string, object>> GetVersionAsync(string versionId)
	{
		string cache = Path.Combine(Paths.CacheDir, "version-" + Paths.SafeName(versionId) + ".json");
		if (File.Exists(cache))
		{
			try
			{
				return Json.Parse(File.ReadAllText(cache, Encoding.UTF8));
			}
			catch
			{
			}
		}
		List<VersionEntry> list = VersionCatalog.LoadCached();
		VersionEntry entry = FindVersion(list, versionId);
		if (entry == null)
		{
			try
			{
				entry = FindVersion(await VersionCatalog.FetchAsync(), versionId);
			}
			catch (Exception ex)
			{
				Log.Write("Nie mozna pobrac listy wersji: " + ex.Message);
			}
		}
		if (entry == null)
		{
			throw new Exception("Nie znaleziono wersji Minecraft " + versionId + " na liscie Mojang.");
		}
		string json;
		try
		{
			json = await Http.GetString(entry.Url);
		}
		catch (Exception ex2)
		{
			throw new Exception("Nie mozna pobrac metadanych wersji " + versionId + ": " + ex2.Message);
		}
		Directory.CreateDirectory(Paths.CacheDir);
		File.WriteAllText(cache, json, new UTF8Encoding(encoderShouldEmitUTF8Identifier: false));
		return Json.Parse(json);
	}

	private async Task<Dictionary<string, object>> GetFabricAsync(string versionId)
	{
		string cache = Path.Combine(Paths.CacheDir, "fabric-" + Paths.SafeName(versionId) + "-0.20.1.json");
		try
		{
			string url = "https://meta.fabricmc.net/v2/versions/loader/" + Uri.EscapeDataString(versionId) + "/0.20.1/profile/json";
			string json = await Http.GetString(url);
			Directory.CreateDirectory(Paths.CacheDir);
			File.WriteAllText(cache, json, new UTF8Encoding(encoderShouldEmitUTF8Identifier: false));
			return Json.Parse(json);
		}
		catch (Exception ex)
		{
			if (File.Exists(cache))
			{
				try
				{
					return Json.Parse(File.ReadAllText(cache, Encoding.UTF8));
				}
				catch
				{
				}
			}
			Log.Write("Fabric niedostepny dla " + versionId + ": " + ex.Message);
			return null;
		}
	}

	public static bool IsFabricCandidate(VersionEntry e)
	{
		if (e == null)
		{
			return false;
		}
		if (!string.IsNullOrEmpty(e.Type) && e.Type.StartsWith("old_", StringComparison.Ordinal))
		{
			return false;
		}
		if (string.IsNullOrEmpty(e.ReleaseTime))
		{
			return false;
		}
		return string.CompareOrdinal(e.ReleaseTime, "2019-04-23") >= 0;
	}

	private static bool ShouldTryFabric(Dictionary<string, object> version, string versionId)
	{
		if (versionId == "1.21.11")
		{
			return true;
		}
		string text = Json.Str(version, "type");
		if (!string.IsNullOrEmpty(text) && text.StartsWith("old_", StringComparison.Ordinal))
		{
			return false;
		}
		string text2 = Json.Str(version, "releaseTime");
		if (text2 == null)
		{
			text2 = Json.Str(version, "time");
		}
		if (string.IsNullOrEmpty(text2))
		{
			return true;
		}
		return string.CompareOrdinal(text2, "2019-04-23") >= 0;
	}

	private static int RequiredJavaMajor(Dictionary<string, object> version)
	{
		long num = Json.Long(version, "javaVersion", "majorVersion");
		if (num >= 8 && num <= 30)
		{
			return (int)num;
		}
		return 8;
	}

	private static bool UsesSplitNatives(Dictionary<string, object> version)
	{
		object[] array = Json.Arr(Json.Get(version, "arguments", "jvm"));
		if (array == null)
		{
			return false;
		}
		object[] array2 = array;
		foreach (object obj in array2)
		{
			if (obj is string text)
			{
				if (text.IndexOf("${natives_directory}/lwjgl", StringComparison.OrdinalIgnoreCase) >= 0)
				{
					return true;
				}
				if (text.IndexOf("${natives_directory}/java", StringComparison.OrdinalIgnoreCase) >= 0)
				{
					return true;
				}
				continue;
			}
			Dictionary<string, object> dictionary = Json.Obj(obj);
			if (dictionary == null)
			{
				continue;
			}
			object obj2 = Json.Get(dictionary, "value");
			if (obj2 == null)
			{
				obj2 = Json.Get(dictionary, "values");
			}
			if (obj2 is string)
			{
				string text2 = (string)obj2;
				if (text2.IndexOf("${natives_directory}/lwjgl", StringComparison.OrdinalIgnoreCase) >= 0)
				{
					return true;
				}
				if (text2.IndexOf("${natives_directory}/java", StringComparison.OrdinalIgnoreCase) >= 0)
				{
					return true;
				}
				continue;
			}
			object[] array3 = Json.Arr(obj2);
			if (array3 == null)
			{
				continue;
			}
			object[] array4 = array3;
			foreach (object obj3 in array4)
			{
				if (obj3 is string text3)
				{
					if (text3.IndexOf("${natives_directory}/lwjgl", StringComparison.OrdinalIgnoreCase) >= 0)
					{
						return true;
					}
					if (text3.IndexOf("${natives_directory}/java", StringComparison.OrdinalIgnoreCase) >= 0)
					{
						return true;
					}
				}
			}
		}
		return false;
	}

	private async Task<string> EnsureJavaAsync(int major)
	{
		string java2 = FindJava(major);
		if (java2 != null)
		{
			return java2;
		}
		int dlMajor = ((major == 16) ? 17 : major);
		Report("Pobieranie Java " + dlMajor + " (Temurin)...", 9);
		string zip = Path.Combine(Paths.RuntimeDir, "temurin" + dlMajor + ".zip");
		string dest = Path.Combine(Paths.RuntimeDir, "temurin" + dlMajor);
		Directory.CreateDirectory(Paths.RuntimeDir);
		string url = "https://api.adoptium.net/v3/binary/latest/" + dlMajor + "/ga/windows/x64/jre/hotspot/normal/eclipse";
		try
		{
			await Http.Download(url, zip, null);
		}
		catch (Exception ex)
		{
			throw new Exception("Nie udalo sie pobrac Java " + dlMajor + " (wymagana dla tej wersji). Sprawdz internet. " + ex.Message);
		}
		Report("Rozpakowywanie Java " + dlMajor + "...", 10);
		try
		{
			if (Directory.Exists(dest))
			{
				Directory.Delete(dest, recursive: true);
			}
			Directory.CreateDirectory(dest);
			ZipFile.ExtractToDirectory(zip, dest);
		}
		catch (Exception ex2)
		{
			throw new Exception("Nie udalo sie rozpakowac Java " + dlMajor + ": " + ex2.Message);
		}
		try
		{
			File.Delete(zip);
		}
		catch
		{
		}
		java2 = FindJava(major);
		if (java2 == null)
		{
			throw new Exception("Nie udalo sie znalezc Java " + dlMajor + " po pobraniu.");
		}
		return java2;
	}

	public static string FindJava(int major)
	{
		int[] array = ((major == 16) ? new int[2] { 16, 17 } : new int[1] { major });
		List<string> list = JavaCandidates();
		int[] array2 = array;
		foreach (int num in array2)
		{
			foreach (string item in list)
			{
				if (JavaMajor(item) == num)
				{
					return item;
				}
			}
		}
		return null;
	}

	private static List<string> JavaCandidates()
	{
		List<string> list = new List<string>();
		HashSet<string> hashSet = new HashSet<string>(StringComparer.OrdinalIgnoreCase);
		List<string> list2 = new List<string>();
		list2.Add(Paths.RuntimeDir);
		list2.Add(Path.Combine(Paths.McDir, "runtime"));
		string folderPath = Environment.GetFolderPath(Environment.SpecialFolder.UserProfile);
		list2.Add(Path.Combine(folderPath, ".jdks"));
		list2.Add(Path.Combine(folderPath, ".lunarclient", "jre"));
		list2.Add(Path.Combine(folderPath, ".tlauncher", "starter", "jre_default"));
		string folderPath2 = Environment.GetFolderPath(Environment.SpecialFolder.ProgramFiles);
		string folderPath3 = Environment.GetFolderPath(Environment.SpecialFolder.ProgramFilesX86);
		list2.Add(Path.Combine(folderPath2, "Java"));
		list2.Add(Path.Combine(folderPath2, "Eclipse Adoptium"));
		list2.Add(Path.Combine(folderPath2, "AdoptOpenJDK"));
		list2.Add(Path.Combine(folderPath2, "Zulu"));
		list2.Add(Path.Combine(folderPath2, "BellSoft"));
		list2.Add(Path.Combine(folderPath2, "Amazon Corretto"));
		list2.Add(Path.Combine(folderPath2, "Microsoft"));
		if (!string.IsNullOrEmpty(folderPath3))
		{
			list2.Add(Path.Combine(folderPath3, "Java"));
		}
		string environmentVariable = Environment.GetEnvironmentVariable("JAVA_HOME");
		if (!string.IsNullOrEmpty(environmentVariable))
		{
			list2.Add(environmentVariable);
		}
		List<string> list3 = new List<string>();
		foreach (string item in list2)
		{
			if (!string.IsNullOrEmpty(item))
			{
				Scan(item, "javaw.exe", 5, list3, null);
			}
		}
		foreach (string item2 in list3)
		{
			if (!string.IsNullOrEmpty(item2) && hashSet.Add(item2))
			{
				list.Add(item2);
			}
		}
		return list;
	}

	private static void Scan(string root, string pattern, int depth, List<string> list, string filter)
	{
		if (depth < 0 || string.IsNullOrEmpty(root) || !Directory.Exists(root))
		{
			return;
		}
		try
		{
			string[] files = Directory.GetFiles(root, pattern);
			foreach (string text in files)
			{
				if (filter == null || text.IndexOf(filter, StringComparison.OrdinalIgnoreCase) >= 0)
				{
					list.Add(text);
				}
			}
			string[] directories = Directory.GetDirectories(root);
			foreach (string root2 in directories)
			{
				Scan(root2, pattern, depth - 1, list, filter);
			}
		}
		catch
		{
		}
	}

	private static int JavaMajor(string exe)
	{
		try
		{
			string directoryName = Path.GetDirectoryName(exe);
			string text = (string.IsNullOrEmpty(directoryName) ? null : Path.GetDirectoryName(directoryName));
			if (!string.IsNullOrEmpty(text))
			{
				string path = Path.Combine(text, "release");
				if (File.Exists(path))
				{
					string input = File.ReadAllText(path, Encoding.UTF8);
					Match match = Regex.Match(input, "JAVA_VERSION=\"([^\"]+)\"");
					if (match.Success)
					{
						return ParseJavaMajor(match.Groups[1].Value);
					}
				}
			}
		}
		catch
		{
		}
		try
		{
			string text2 = (exe ?? "").ToLowerInvariant();
			if (text2.IndexOf("1.8") >= 0)
			{
				return 8;
			}
			Match match2 = Regex.Match(text2, "(?:jdk|jre|java|temurin|zulu|corretto)[-_]?(\\d+)");
			if (match2.Success && int.TryParse(match2.Groups[1].Value, out var result))
			{
				return result;
			}
		}
		catch
		{
		}
		return 0;
	}

	private static int ParseJavaMajor(string ver)
	{
		if (string.IsNullOrEmpty(ver))
		{
			return 0;
		}
		if (ver.StartsWith("1.", StringComparison.Ordinal))
		{
			string text = ver.Substring(2);
			int num = text.IndexOf('.');
			if (num >= 0)
			{
				text = text.Substring(0, num);
			}
			if (int.TryParse(text, out var result))
			{
				return result;
			}
			return 0;
		}
		int i;
		for (i = 0; i < ver.Length && char.IsDigit(ver[i]); i++)
		{
		}
		if (i == 0)
		{
			return 0;
		}
		if (!int.TryParse(ver.Substring(0, i), out var result2))
		{
			return 0;
		}
		return result2;
	}

	public static string DescribeJava()
	{
		StringBuilder stringBuilder = new StringBuilder();
		int[] array = new int[4] { 8, 17, 21, 25 };
		int[] array2 = array;
		foreach (int num in array2)
		{
			string text = FindJava(num);
			if (text != null)
			{
				if (stringBuilder.Length > 0)
				{
					stringBuilder.Append("; ");
				}
				stringBuilder.Append("Java ").Append(num).Append(": ")
					.Append(text);
			}
		}
		if (stringBuilder.Length != 0)
		{
			return stringBuilder.ToString();
		}
		return null;
	}

	private async Task<string> EnsureClientAsync(Dictionary<string, object> version, string versionId)
	{
		long expected = Json.Long(version, "downloads", "client", "size");
		string mcJar = Path.Combine(Paths.McVersions, versionId, versionId + ".jar");
		if (IsCompleteClientJar(mcJar, expected))
		{
			return mcJar;
		}
		string cache = Path.Combine(Paths.CacheDir, "client-" + Paths.SafeName(versionId) + ".jar");
		if (IsCompleteClientJar(cache, expected))
		{
			return cache;
		}
		string url = Json.Str(version, "downloads", "client", "url");
		if (url == null)
		{
			throw new Exception("Brak adresu client.jar w metadanych wersji.");
		}
		Directory.CreateDirectory(Paths.CacheDir);
		await Http.Download(url, cache, null);
		return cache;
	}

	private static bool IsCompleteClientJar(string path, long expected)
	{
		try
		{
			if (!File.Exists(path))
			{
				return false;
			}
			long length = new FileInfo(path).Length;
			if (length <= 0)
			{
				return false;
			}
			return expected <= 0 || length == expected;
		}
		catch
		{
			return false;
		}
	}

	private void CollectLibraries(Dictionary<string, object> version, Dictionary<string, object> fabric, bool splitNatives, List<Lib> libs, List<Lib> nativeLibs)
	{
		object[] array = Json.Arr(Json.Get(version, "libraries"));
		if (array != null)
		{
			object[] array2 = array;
			foreach (object o in array2)
			{
				Dictionary<string, object> dictionary = Json.Obj(o);
				if (dictionary != null)
				{
					AddLib(dictionary, fabric: false, splitNatives, libs, nativeLibs);
				}
			}
		}
		array = ((fabric != null) ? Json.Arr(Json.Get(fabric, "libraries")) : null);
		if (array != null)
		{
			object[] array3 = array;
			foreach (object o2 in array3)
			{
				Dictionary<string, object> dictionary2 = Json.Obj(o2);
				if (dictionary2 != null)
				{
					AddLib(dictionary2, fabric: true, splitNatives, libs, nativeLibs);
				}
			}
		}
		HashSet<string> overrides = new HashSet<string>();
		foreach (Lib lib in libs)
		{
			if (lib.Fabric)
			{
				overrides.Add(GaLib(lib.Name));
			}
		}
		foreach (Lib nativeLib in nativeLibs)
		{
			if (nativeLib.Fabric)
			{
				overrides.Add(GaLib(nativeLib.Name));
			}
		}
		if (overrides.Count > 0)
		{
			libs.RemoveAll((Lib l) => !l.Fabric && overrides.Contains(GaLib(l.Name)));
			nativeLibs.RemoveAll((Lib l) => !l.Fabric && overrides.Contains(GaLib(l.Name)));
		}
	}

	private static string GaLib(string name)
	{
		if (name == null)
		{
			return "";
		}
		int num = name.IndexOf(':');
		if (num < 0)
		{
			return name;
		}
		int num2 = name.IndexOf(':', num + 1);
		if (num2 >= 0)
		{
			return name.Substring(0, num2);
		}
		return name;
	}

	private void AddLib(Dictionary<string, object> l, bool fabric, bool splitNatives, List<Lib> libs, List<Lib> nativeLibs)
	{
		if (!RulesAllow(Json.Get(l, "rules")))
		{
			return;
		}
		string text = Json.Str(l, "name");
		if (text == null)
		{
			return;
		}
		bool flag = text.IndexOf("natives-windows-arm64", StringComparison.OrdinalIgnoreCase) >= 0;
		bool flag2 = text.IndexOf("natives-windows-x86", StringComparison.OrdinalIgnoreCase) >= 0;
		if (flag || flag2)
		{
			return;
		}
		bool flag3 = Json.Get(l, "natives", "windows") != null;
		bool flag4 = !flag3 && text.IndexOf(":natives-windows", StringComparison.OrdinalIgnoreCase) >= 0;
		bool flag5 = flag3 || flag4;
		Lib lib = new Lib();
		lib.Name = text;
		lib.Fabric = fabric;
		lib.Native = flag5;
		lib.OnClasspath = !flag3 && (!flag5 || (flag4 && splitNatives));
		lib.SkipFlatExtract = flag4 && splitNatives;
		Dictionary<string, object> dictionary = Json.Obj(Json.Get(l, "downloads", "artifact"));
		if (dictionary != null)
		{
			lib.RelPath = Json.Str(dictionary, "path");
			lib.Url = Json.Str(dictionary, "url");
			lib.Sha1 = Json.Str(dictionary, "sha1");
			lib.Size = Json.Long(dictionary, "size");
		}
		if (lib.RelPath == null)
		{
			lib.RelPath = MavenPath(text);
		}
		if (lib.Url == null)
		{
			string text2 = Json.Str(l, "url");
			if (string.IsNullOrEmpty(text2))
			{
				text2 = "https://libraries.minecraft.net/";
			}
			if (!text2.EndsWith("/"))
			{
				text2 += "/";
			}
			lib.Url = text2 + lib.RelPath.Replace('\\', '/');
		}
		if (flag3)
		{
			string text3 = Json.Str(Json.Obj(Json.Get(l, "natives")), "windows");
			string text4 = (Environment.Is64BitOperatingSystem ? "64" : "32");
			if (text3 != null)
			{
				text3 = text3.Replace("${arch}", text4);
			}
			Dictionary<string, object> dictionary2 = Json.Obj(Json.Get(l, "downloads", "classifiers"));
			Dictionary<string, object> dictionary3 = null;
			if (dictionary2 != null)
			{
				if (text3 != null)
				{
					dictionary3 = Json.Obj(Json.Get(dictionary2, text3));
				}
				if (dictionary3 == null)
				{
					dictionary3 = Json.Obj(Json.Get(dictionary2, "natives-windows"));
				}
				if (dictionary3 == null)
				{
					dictionary3 = Json.Obj(Json.Get(dictionary2, "natives-windows-" + text4));
				}
				if (dictionary3 == null)
				{
					dictionary3 = Json.Obj(Json.Get(dictionary2, "natives-windows-64"));
				}
				if (dictionary3 == null)
				{
					dictionary3 = Json.Obj(Json.Get(dictionary2, "natives-windows-32"));
				}
			}
			if (dictionary3 != null)
			{
				string text5 = Json.Str(dictionary3, "path");
				if (text5 != null)
				{
					lib.RelPath = text5;
				}
				string text6 = Json.Str(dictionary3, "url");
				if (text6 != null)
				{
					lib.Url = text6;
				}
				lib.Sha1 = Json.Str(dictionary3, "sha1");
				lib.Size = Json.Long(dictionary3, "size");
			}
			else
			{
				lib.RelPath = MavenPath(text + ":natives-windows");
				string text7 = "https://libraries.minecraft.net/";
				lib.Url = text7 + lib.RelPath;
			}
		}
		if (flag5)
		{
			nativeLibs.Add(lib);
		}
		else
		{
			libs.Add(lib);
		}
	}

	private static string MavenPath(string name)
	{
		string[] array = name.Split(new char[1] { ':' });
		string text = array[0];
		string text2 = ((array.Length > 1) ? array[1] : "library");
		string text3 = ((array.Length > 2) ? array[2] : "1.0");
		string text4 = ((array.Length > 3) ? ("-" + array[3]) : "");
		return text.Replace('.', '/') + "/" + text2 + "/" + text3 + "/" + text2 + "-" + text3 + text4 + ".jar";
	}

	private static bool RulesAllow(object rulesObj)
	{
		object[] array = Json.Arr(rulesObj);
		if (array == null || array.Length == 0)
		{
			return true;
		}
		bool result = false;
		object[] array2 = array;
		foreach (object o in array2)
		{
			Dictionary<string, object> dictionary = Json.Obj(o);
			if (dictionary == null)
			{
				continue;
			}
			string text = Json.Str(dictionary, "action");
			bool flag = true;
			Dictionary<string, object> dictionary2 = Json.Obj(Json.Get(dictionary, "os"));
			if (dictionary2 != null)
			{
				string text2 = Json.Str(dictionary2, "name");
				string text3 = Json.Str(dictionary2, "arch");
				if (text2 != null && text2 != "windows")
				{
					flag = false;
				}
				if (text3 != null && text3 != "x86_64" && text3 != "amd64" && text3 != "x64")
				{
					flag = false;
				}
			}
			if (Json.Get(dictionary, "features") != null)
			{
				flag = false;
			}
			if (flag)
			{
				result = text == "allow";
			}
		}
		return result;
	}

	private async Task EnsureLibsAsync(List<Lib> libs, List<Lib> nativeLibs, int start, int end)
	{
		List<Lib> all = new List<Lib>();
		all.AddRange(libs);
		all.AddRange(nativeLibs);
		int total = all.Count;
		int done = 0;
		SemaphoreSlim sem = new SemaphoreSlim(6);
		List<Task> tasks = new List<Task>();
		foreach (Lib item in all)
		{
			string text = Path.Combine(Paths.McLibraries, item.RelPath.Replace('/', '\\'));
			string text2 = Path.Combine(Paths.LibrariesDir, item.RelPath.Replace('/', '\\'));
			if (File.Exists(text))
			{
				item.FullPath = text;
				Interlocked.Increment(ref done);
				continue;
			}
			if (File.Exists(text2))
			{
				item.FullPath = text2;
				Interlocked.Increment(ref done);
				continue;
			}
			Lib current = item;
			string targetPath = text2;
			tasks.Add(Task.Run(async delegate
			{
				await sem.WaitAsync();
				try
				{
					int num = default(int);
					_ = num;
					_ = 1;
					try
					{
						if (!File.Exists(targetPath))
						{
							Directory.CreateDirectory(Path.GetDirectoryName(targetPath));
							await Http.Download(current.Url, targetPath, null);
						}
						current.FullPath = targetPath;
					}
					catch (Exception ex)
					{
						Log.Write("Nie udalo sie pobrac " + current.Name + ": " + ex.Message);
						throw;
					}
				}
				finally
				{
					sem.Release();
					int num2 = Interlocked.Increment(ref done);
					if (num2 % 5 == 0 || num2 == total)
					{
						int percent = start + (int)((long)(end - start) * (long)num2 / Math.Max(1, total));
						Report("Pobieranie bibliotek: " + num2 + "/" + total, percent);
					}
				}
			}));
		}
		if (tasks.Count > 0)
		{
			await Task.WhenAll(tasks);
		}
		if (done < total)
		{
			throw new Exception("Nie udalo sie przygotowac wszystkich bibliotek (" + done + "/" + total + ").");
		}
	}

	private void ExtractNatives(List<Lib> nativeLibs, string nativesDir)
	{
		Directory.CreateDirectory(nativesDir);
		string[] array = new string[4] { "lwjgl", "jna", "java", "netty" };
		foreach (string path in array)
		{
			try
			{
				Directory.CreateDirectory(Path.Combine(nativesDir, path));
			}
			catch
			{
			}
		}
		foreach (Lib nativeLib in nativeLibs)
		{
			if (nativeLib.SkipFlatExtract || nativeLib.FullPath == null || !File.Exists(nativeLib.FullPath))
			{
				continue;
			}
			try
			{
				using ZipArchive zipArchive = ZipFile.OpenRead(nativeLib.FullPath);
				foreach (ZipArchiveEntry entry in zipArchive.Entries)
				{
					if (string.IsNullOrEmpty(entry.Name) || !entry.Name.EndsWith(".dll", StringComparison.OrdinalIgnoreCase))
					{
						continue;
					}
					string text = Path.Combine(nativesDir, entry.Name);
					try
					{
						if (!File.Exists(text))
						{
							goto IL_0127;
						}
						long num = 0L;
						try
						{
							num = new FileInfo(text).Length;
						}
						catch
						{
							num = -1L;
						}
						if (num != entry.Length)
						{
							goto IL_0127;
						}
						goto end_IL_00f7;
						IL_0127:
						entry.ExtractToFile(text, overwrite: true);
						end_IL_00f7:;
					}
					catch (Exception ex)
					{
						Log.Write("Natives " + nativeLib.Name + " (" + entry.Name + "): " + ex.Message);
					}
				}
			}
			catch (Exception ex2)
			{
				Log.Write("Natives " + nativeLib.Name + ": " + ex2.Message);
			}
		}
	}

	private async Task<AssetsResult> EnsureAssetsAsync(Dictionary<string, object> version, int start, int end)
	{
		string indexId = Json.Str(version, "assetIndex", "id");
		string indexUrl = Json.Str(version, "assetIndex", "url");
		if (indexId == null)
		{
			indexId = Json.Str(version, "assets");
		}
		if (indexId == null)
		{
			throw new Exception("Brak informacji o assetach.");
		}
		string root = Paths.McAssets;
		string indexFile = Path.Combine(root, "indexes", indexId + ".json");
		if (!File.Exists(indexFile))
		{
			root = Path.Combine(Paths.DataDir, "assets");
			indexFile = Path.Combine(root, "indexes", indexId + ".json");
			if (!File.Exists(indexFile))
			{
				if (indexUrl == null)
				{
					throw new Exception("Brak indeksu assetow: " + indexId);
				}
				Directory.CreateDirectory(Path.GetDirectoryName(indexFile));
				await Http.Download(indexUrl, indexFile, null);
			}
		}
		Dictionary<string, object> index = Json.Parse(File.ReadAllText(indexFile, Encoding.UTF8));
		Dictionary<string, object> objects = Json.Obj(Json.Get(index, "objects"));
		AssetsResult result = new AssetsResult
		{
			Root = root,
			IndexId = indexId,
			GameAssetsDir = root
		};
		if (objects == null)
		{
			return result;
		}
		List<string> missing = new List<string>();
		HashSet<string> missingSet = new HashSet<string>(StringComparer.OrdinalIgnoreCase);
		foreach (KeyValuePair<string, object> item in objects)
		{
			Dictionary<string, object> dictionary = Json.Obj(item.Value);
			if (dictionary == null)
			{
				continue;
			}
			string text = Json.Str(dictionary, "hash");
			if (text != null && text.Length >= 2)
			{
				string path = Path.Combine(root, "objects", text.Substring(0, 2), text);
				if (!File.Exists(path) && missingSet.Add(text))
				{
					missing.Add(text);
				}
			}
		}
		int total = missing.Count;
		if (total > 0)
		{
			Report("Pobieranie assetow: 0/" + total, start);
			int done = 0;
			SemaphoreSlim sem = new SemaphoreSlim(12);
			List<Task> tasks = new List<Task>();
			foreach (string item2 in missing)
			{
				string h = item2;
				tasks.Add(Task.Run(async delegate
				{
					await sem.WaitAsync();
					try
					{
						string path2 = Path.Combine(root, "objects", h.Substring(0, 2), h);
						if (!File.Exists(path2))
						{
							Directory.CreateDirectory(Path.GetDirectoryName(path2));
							await Http.Download("https://resources.download.minecraft.net/" + h.Substring(0, 2) + "/" + h, path2, null);
						}
					}
					finally
					{
						sem.Release();
						int num = Interlocked.Increment(ref done);
						if (num % 20 == 0 || num == total)
						{
							int percent = start + (int)((long)(end - start) * (long)num / Math.Max(1, total));
							Report("Pobieranie assetow: " + num + "/" + total, percent);
						}
					}
				}));
			}
			await Task.WhenAll(tasks);
		}
		bool isVirtual = Json.Bool(index, "virtual");
		bool mapResources = Json.Bool(index, "map_to_resources");
		if (isVirtual)
		{
			string text2 = Path.Combine(root, "virtual", Paths.SafeName(indexId));
			CopyObjectsToDirectory(root, objects, text2);
			result.GameAssetsDir = text2;
		}
		else if (mapResources)
		{
			string text3 = Path.Combine(Paths.McDir, "resources");
			CopyObjectsToDirectory(root, objects, text3);
			result.GameAssetsDir = text3;
		}
		return result;
	}

	private static void CopyObjectsToDirectory(string root, Dictionary<string, object> objects, string targetDir)
	{
		int num = 0;
		int num2 = 0;
		foreach (KeyValuePair<string, object> @object in objects)
		{
			Dictionary<string, object> dictionary = Json.Obj(@object.Value);
			if (dictionary == null)
			{
				continue;
			}
			string text = Json.Str(dictionary, "hash");
			if (text == null || text.Length < 2)
			{
				continue;
			}
			string text2 = Path.Combine(root, "objects", text.Substring(0, 2), text);
			if (!File.Exists(text2))
			{
				continue;
			}
			string text3 = @object.Key.Replace('\\', '/');
			while (text3.StartsWith("/", StringComparison.Ordinal))
			{
				text3 = text3.Substring(1);
			}
			if (text3.Length == 0 || text3.Contains(".."))
			{
				continue;
			}
			string text4 = Path.Combine(targetDir, text3.Replace('/', Path.DirectorySeparatorChar));
			try
			{
				if (File.Exists(text4))
				{
					try
					{
						if (new FileInfo(text4).Length == new FileInfo(text2).Length)
						{
							continue;
						}
					}
					catch
					{
					}
				}
				Directory.CreateDirectory(Path.GetDirectoryName(text4));
				File.Copy(text2, text4, overwrite: true);
				num++;
			}
			catch (Exception ex)
			{
				num2++;
				if (num2 <= 3)
				{
					Log.Write("Kopiowanie assetu " + @object.Key + ": " + ex.Message);
				}
			}
		}
		if (num > 0)
		{
			Log.Write("Skopiowano zasoby do " + targetDir + ": " + num);
		}
	}

	private string EnsureMod(string versionId)
	{
		string text = ModFileNameFor(versionId);
		string name = ModResourceNameFor(versionId);
		string text2 = Path.Combine(Paths.CacheDir, text);
		Directory.CreateDirectory(Paths.CacheDir);
		Assembly executingAssembly = Assembly.GetExecutingAssembly();
		Stream manifestResourceStream = executingAssembly.GetManifestResourceStream(name);
		if (manifestResourceStream != null)
		{
			using (manifestResourceStream)
			{
				bool flag = true;
				if (File.Exists(text2))
				{
					try
					{
						flag = new FileInfo(text2).Length != manifestResourceStream.Length;
					}
					catch
					{
						flag = true;
					}
				}
				if (flag)
				{
					using FileStream destination = File.Create(text2);
					manifestResourceStream.CopyTo(destination);
				}
			}
		}
		else
		{
			string text3 = Path.Combine(Paths.AppDir, "assets", "mods", text);
			if (!File.Exists(text3))
			{
				throw new Exception("Brak pliku moda: " + text3);
			}
			bool flag2 = true;
			if (File.Exists(text2))
			{
				try
				{
					flag2 = new FileInfo(text2).Length != new FileInfo(text3).Length;
				}
				catch
				{
					flag2 = true;
				}
			}
			if (flag2)
			{
				File.Copy(text3, text2, overwrite: true);
			}
		}
		try
		{
			Directory.CreateDirectory(Paths.ModsDir);
			string text4 = Path.Combine(Paths.ModsDir, text);
			bool flag3 = true;
			if (File.Exists(text4))
			{
				try
				{
					flag3 = new FileInfo(text4).Length != new FileInfo(text2).Length;
				}
				catch
				{
					flag3 = true;
				}
			}
			if (flag3)
			{
				File.Copy(text2, text4, overwrite: true);
			}
			string[] files = Directory.GetFiles(Paths.ModsDir, "nonclient-*.jar");
			foreach (string path in files)
			{
				if (!string.Equals(Path.GetFileName(path), text, StringComparison.OrdinalIgnoreCase))
				{
					try
					{
						File.Delete(path);
					}
					catch
					{
					}
				}
			}
		}
		catch (Exception ex)
		{
			Log.Write("Kopia moda do data\\mods pominięta: " + ex.Message);
		}
		return text2;
	}

	private void CleanupOldMods()
	{
		string path = Path.Combine(Paths.McDir, "mods");
		if (Directory.Exists(path))
		{
			try
			{
				Directory.CreateDirectory(Paths.BackupModsDir);
			}
			catch
			{
			}
			MoveToBackup(Directory.GetFiles(path, "pvphud-*.jar"));
			MoveToBackup(Directory.GetFiles(path, "nonclient-*.jar"));
		}
	}

	private void MoveToBackup(string[] files)
	{
		foreach (string text in files)
		{
			try
			{
				string text2 = Path.Combine(Paths.BackupModsDir, Path.GetFileName(text));
				if (File.Exists(text2))
				{
					File.Delete(text2);
				}
				File.Move(text, text2);
				Log.Write("Przeniesiono do backupu: " + text);
			}
			catch (Exception ex)
			{
				Log.Write("Nie mozna przeniesc " + text + ": " + ex.Message);
			}
		}
	}

	private LaunchPlan BuildPlan(Dictionary<string, object> version, Dictionary<string, object> fabric, string versionId, string java, string nativesDir, string clientJar, List<Lib> libs, List<Lib> nativeLibs, AssetsResult assets, string modPath)
	{
		bool flag = fabric != null;
		List<string> list = new List<string>();
		foreach (Lib lib in libs)
		{
			if (!lib.Native && lib.OnClasspath && lib.FullPath != null && File.Exists(lib.FullPath))
			{
				list.Add(lib.FullPath);
			}
		}
		foreach (Lib nativeLib in nativeLibs)
		{
			if (nativeLib.OnClasspath && nativeLib.FullPath != null && File.Exists(nativeLib.FullPath))
			{
				list.Add(nativeLib.FullPath);
			}
		}
		list.Add(clientJar);
		string text = string.Join(";", list.Distinct().ToArray());
		string text2 = OfflineUuid.For(cfg.Nick);
		Dictionary<string, string> dictionary = new Dictionary<string, string>();
		dictionary["auth_player_name"] = cfg.Nick;
		dictionary["version_name"] = "NonClient " + versionId;
		dictionary["game_directory"] = Paths.McDir;
		dictionary["assets_root"] = assets.Root;
		dictionary["game_assets"] = assets.GameAssetsDir;
		dictionary["assets_index_name"] = assets.IndexId;
		dictionary["auth_uuid"] = text2;
		dictionary["auth_access_token"] = "0";
		dictionary["auth_session"] = "token:0:" + text2;
		dictionary["user_properties"] = "{}";
		dictionary["clientid"] = "";
		dictionary["auth_xuid"] = "";
		dictionary["user_type"] = "legacy";
		dictionary["version_type"] = "release";
		dictionary["natives_directory"] = nativesDir;
		dictionary["launcher_name"] = "NonClient";
		dictionary["launcher_version"] = "1.0";
		dictionary["classpath"] = text;
		dictionary["resolution_width"] = "1280";
		dictionary["resolution_height"] = "720";
		List<string> list2 = new List<string>();
		list2.Add("-Xms512M");
		list2.Add("-Xmx" + cfg.RamMb + "M");
		list2.Add("-XX:+UseG1GC");
		object[] array = Json.Arr(Json.Get(version, "arguments", "jvm"));
		if (array != null)
		{
			object[] array2 = array;
			foreach (object o in array2)
			{
				AddArgs(list2, o, dictionary);
			}
		}
		bool flag2 = false;
		foreach (string item in list2)
		{
			if (item.StartsWith("-Djava.library.path=", StringComparison.Ordinal))
			{
				flag2 = true;
				break;
			}
		}
		if (!flag2)
		{
			list2.Add("-Djava.library.path=" + nativesDir);
		}
		if (array == null)
		{
			list2.Add("-Dminecraft.launcher.brand=NonClient");
			list2.Add("-Dminecraft.launcher.version=1.0");
		}
		bool flag3 = false;
		foreach (string item2 in list2)
		{
			if (item2 == "-cp" || item2 == "-classpath")
			{
				flag3 = true;
				break;
			}
		}
		if (!flag3)
		{
			list2.Add("-cp");
			list2.Add(text);
		}
		if (flag)
		{
			object[] array3 = Json.Arr(Json.Get(fabric, "arguments", "jvm"));
			if (array3 != null)
			{
				object[] array4 = array3;
				foreach (object o2 in array4)
				{
					AddArgs(list2, o2, dictionary);
				}
			}
			string text3 = Paths.UserModsDir(versionId);
			try
			{
				Directory.CreateDirectory(text3);
			}
			catch
			{
			}
			list2.Add("-Dfabric.modsFolder=" + text3);
			if (modPath != null)
			{
				list2.Add("-Dfabric.addMods=" + modPath);
			}
			string text4 = Json.Str(fabric, "mainClass");
			if (text4 == null)
			{
				throw new Exception("Brak mainClass w profilu Fabric.");
			}
			list2.Add(text4);
		}
		else
		{
			string text5 = Json.Str(version, "mainClass");
			if (text5 == null)
			{
				throw new Exception("Brak mainClass w metadanych wersji.");
			}
			list2.Add(text5);
		}
		object[] array5 = Json.Arr(Json.Get(version, "arguments", "game"));
		if (array5 != null)
		{
			object[] array6 = array5;
			foreach (object o3 in array6)
			{
				AddArgs(list2, o3, dictionary);
			}
		}
		else
		{
			string text6 = Json.Str(version, "minecraftArguments");
			if (text6 == null)
			{
				throw new Exception("Brak argumentow uruchomienia w metadanych wersji.");
			}
			foreach (string item3 in SplitCommandLine(text6))
			{
				list2.Add(Subst(item3, dictionary));
			}
		}
		if (flag)
		{
			object[] array7 = Json.Arr(Json.Get(fabric, "arguments", "game"));
			if (array7 != null)
			{
				object[] array8 = array7;
				foreach (object o4 in array8)
				{
					AddArgs(list2, o4, dictionary);
				}
			}
		}
		StringBuilder stringBuilder = new StringBuilder();
		foreach (string item4 in list2)
		{
			if (stringBuilder.Length > 0)
			{
				stringBuilder.Append(' ');
			}
			stringBuilder.Append(Quote(item4));
		}
		LaunchPlan launchPlan = new LaunchPlan();
		launchPlan.Java = java;
		launchPlan.Arguments = stringBuilder.ToString();
		launchPlan.WorkingDir = Paths.McDir;
		return launchPlan;
	}

	private void AddArgs(List<string> args, object o, Dictionary<string, string> repl)
	{
		if (o is string s)
		{
			args.Add(Subst(s, repl));
			return;
		}
		Dictionary<string, object> dictionary = Json.Obj(o);
		if (dictionary == null || !RulesAllow(Json.Get(dictionary, "rules")))
		{
			return;
		}
		object obj = Json.Get(dictionary, "value");
		if (obj == null)
		{
			obj = Json.Get(dictionary, "values");
		}
		if (obj == null)
		{
			return;
		}
		if (obj is string s2)
		{
			args.Add(Subst(s2, repl));
			return;
		}
		object[] array = Json.Arr(obj);
		if (array == null)
		{
			return;
		}
		object[] array2 = array;
		foreach (object obj2 in array2)
		{
			if (obj2 is string s3)
			{
				args.Add(Subst(s3, repl));
			}
		}
	}

	private static List<string> SplitCommandLine(string s)
	{
		List<string> list = new List<string>();
		StringBuilder stringBuilder = new StringBuilder();
		bool flag = false;
		bool flag2 = false;
		foreach (char c in s)
		{
			if (c == '"')
			{
				flag = !flag;
				flag2 = true;
			}
			else if (!flag && char.IsWhiteSpace(c))
			{
				if (flag2)
				{
					list.Add(stringBuilder.ToString());
					stringBuilder.Length = 0;
					flag2 = false;
				}
			}
			else
			{
				stringBuilder.Append(c);
				flag2 = true;
			}
		}
		if (flag2)
		{
			list.Add(stringBuilder.ToString());
		}
		return list;
	}

	private static string Subst(string s, Dictionary<string, string> repl)
	{
		foreach (KeyValuePair<string, string> item in repl)
		{
			s = s.Replace("${" + item.Key + "}", (item.Value == null) ? "" : item.Value);
		}
		return s;
	}

	private static string Quote(string s)
	{
		if (s == null)
		{
			return "\"\"";
		}
		if (s.Length == 0)
		{
			return "\"\"";
		}
		bool flag = false;
		foreach (char c in s)
		{
			if (c == ' ' || c == '\t' || c == '"')
			{
				flag = true;
				break;
			}
		}
		if (!flag)
		{
			return s;
		}
		StringBuilder stringBuilder = new StringBuilder();
		stringBuilder.Append('"');
		int num = 0;
		foreach (char c2 in s)
		{
			switch (c2)
			{
			case '\\':
				num++;
				break;
			case '"':
				stringBuilder.Append('\\', num * 2 + 1);
				stringBuilder.Append('"');
				num = 0;
				break;
			default:
				stringBuilder.Append('\\', num);
				num = 0;
				stringBuilder.Append(c2);
				break;
			}
		}
		stringBuilder.Append('\\', num * 2);
		stringBuilder.Append('"');
		return stringBuilder.ToString();
	}
}
