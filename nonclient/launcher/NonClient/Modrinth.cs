using System;
using System.Collections.Generic;
using System.Globalization;
using System.IO;
using System.Security.Cryptography;
using System.Text;
using System.Threading.Tasks;

namespace NonClient;

internal static class Modrinth
{
	private const string Api = "https://api.modrinth.com/v2";

	public static async Task<List<ModSearchResult>> SearchAsync(string query, string gameVersion, int limit)
	{
		string facets = "[[\"project_type:mod\"],[\"categories:fabric\"],[\"versions:" + gameVersion + "\"]]";
		string url = "https://api.modrinth.com/v2/search?query=" + Uri.EscapeDataString(query ?? "") + "&facets=" + Uri.EscapeDataString(facets) + "&index=downloads&limit=" + limit.ToString(CultureInfo.InvariantCulture);
		Dictionary<string, object> root = Json.Parse(await Http.GetString(url));
		object[] hits = Json.Arr(Json.Get(root, "hits"));
		List<ModSearchResult> list = new List<ModSearchResult>();
		if (hits != null)
		{
			object[] array = hits;
			foreach (object o in array)
			{
				Dictionary<string, object> dictionary = Json.Obj(o);
				if (dictionary != null)
				{
					ModSearchResult modSearchResult = new ModSearchResult();
					modSearchResult.ProjectId = Json.Str(dictionary, "project_id");
					modSearchResult.Slug = Json.Str(dictionary, "slug");
					modSearchResult.Title = Json.Str(dictionary, "title");
					modSearchResult.Description = Json.Str(dictionary, "description");
					modSearchResult.Author = Json.Str(dictionary, "author");
					modSearchResult.Downloads = Json.Long(dictionary, "downloads");
					if (!string.IsNullOrEmpty(modSearchResult.ProjectId))
					{
						list.Add(modSearchResult);
					}
				}
			}
		}
		return list;
	}

	/// <summary>Strona wynikow (offset/limit), opcjonalnie z kategoria Modrinth (np. optimization).</summary>
	public static async Task<List<ModSearchResult>> SearchPageAsync(string query, string gameVersion, string category, int offset, int limit)
	{
		string facets = "[[\"project_type:mod\"],[\"categories:fabric\"],[\"versions:" + gameVersion + "\"]" + (string.IsNullOrEmpty(category) ? "" : ",[\"categories:" + category + "\"]") + "]";
		string index = string.IsNullOrEmpty(query) ? "downloads" : "relevance";
		string url = "https://api.modrinth.com/v2/search?query=" + Uri.EscapeDataString(query ?? "") + "&facets=" + Uri.EscapeDataString(facets) + "&index=" + index + "&offset=" + offset.ToString(CultureInfo.InvariantCulture) + "&limit=" + limit.ToString(CultureInfo.InvariantCulture);
		Dictionary<string, object> root = Json.Parse(await Http.GetString(url));
		object[] hits = Json.Arr(Json.Get(root, "hits"));
		List<ModSearchResult> list = new List<ModSearchResult>();
		if (hits != null)
		{
			foreach (object o in hits)
			{
				Dictionary<string, object> d = Json.Obj(o);
				if (d == null)
				{
					continue;
				}
				ModSearchResult r = new ModSearchResult();
				r.ProjectId = Json.Str(d, "project_id");
				r.Slug = Json.Str(d, "slug");
				r.Title = Json.Str(d, "title");
				r.Description = Json.Str(d, "description");
				r.Author = Json.Str(d, "author");
				r.Downloads = Json.Long(d, "downloads");
				r.IconUrl = Json.Str(d, "icon_url");
				if (!string.IsNullOrEmpty(r.ProjectId))
				{
					list.Add(r);
				}
			}
		}
		return list;
	}

	public static async Task<List<string>> InstallAsync(string projectId, string gameVersion, string modsDir)
	{
		List<string> downloaded = new List<string>();
		HashSet<string> seen = new HashSet<string>(StringComparer.OrdinalIgnoreCase);
		await InstallInternal(projectId, gameVersion, modsDir, seen, downloaded, 0);
		return downloaded;
	}

	private static async Task InstallInternal(string projectId, string gameVersion, string modsDir, HashSet<string> seen, List<string> downloaded, int depth)
	{
		if (depth > 6 || string.IsNullOrEmpty(projectId) || !seen.Add(projectId))
		{
			return;
		}
		string url = "https://api.modrinth.com/v2/project/" + Uri.EscapeDataString(projectId) + "/version?loaders=" + Uri.EscapeDataString("[\"fabric\"]") + "&game_versions=" + Uri.EscapeDataString("[\"" + gameVersion + "\"]");
		object[] vers = Json.Arr(Json.ParseAny(await Http.GetString(url)));
		if (vers == null || vers.Length == 0)
		{
			throw new Exception("Brak wersji moda dla Fabric " + gameVersion);
		}
		Dictionary<string, object> v = Json.Obj(vers[0]);
		if (v == null)
		{
			throw new Exception("Niepoprawne dane moda.");
		}
		object[] deps = Json.Arr(Json.Get(v, "dependencies"));
		object[] array = default(object[]);
		int num2 = default(int);
		if (deps != null)
		{
			int num = default(int);
			if (num == 1)
			{
				goto IL_0280;
			}
			array = deps;
			num2 = 0;
			goto IL_034e;
		}
		goto IL_0364;
		IL_0364:
		object[] files = Json.Arr(Json.Get(v, "files"));
		if (files == null || files.Length == 0)
		{
			throw new Exception("Mod nie zawiera pliku do pobrania.");
		}
		Dictionary<string, object> chosen = null;
		object[] array2 = files;
		foreach (object o2 in array2)
		{
			Dictionary<string, object> dictionary = Json.Obj(o2);
			if (dictionary != null)
			{
				if (chosen == null)
				{
					chosen = dictionary;
				}
				object obj = Json.Get(dictionary, "primary");
				if (obj is bool && (bool)obj)
				{
					chosen = dictionary;
					break;
				}
			}
		}
		if (chosen == null)
		{
			throw new Exception("Brak pliku moda.");
		}
		string fileUrl = Json.Str(chosen, "url");
		string filename = Path.GetFileName(Json.Str(chosen, "filename"));
		if (string.IsNullOrEmpty(fileUrl) || string.IsNullOrEmpty(filename))
		{
			throw new Exception("Brak danych pliku moda.");
		}
		if (!filename.EndsWith(".jar", StringComparison.OrdinalIgnoreCase))
		{
			throw new Exception("Niepoprawny plik moda: " + filename);
		}
		long size = Json.Long(chosen, "size");
		string sha1 = Json.Str(chosen, "hashes", "sha1");
		Directory.CreateDirectory(modsDir);
		string dest = Path.Combine(modsDir, filename);
		bool ok = false;
		if (File.Exists(dest))
		{
			try
			{
				ok = size <= 0 || new FileInfo(dest).Length == size;
			}
			catch
			{
				ok = false;
			}
			if (ok && !string.IsNullOrEmpty(sha1))
			{
				try
				{
					ok = string.Equals(Sha1File(dest), sha1, StringComparison.OrdinalIgnoreCase);
				}
				catch
				{
					ok = false;
				}
			}
		}
		if (!ok)
		{
			await Http.Download(fileUrl, dest, null);
			if (!string.IsNullOrEmpty(sha1))
			{
				string a = Sha1File(dest);
				if (!string.Equals(a, sha1, StringComparison.OrdinalIgnoreCase))
				{
					try
					{
						File.Delete(dest);
					}
					catch
					{
					}
					throw new Exception("Niepoprawny plik moda (SHA1): " + filename);
				}
			}
		}
		if (!downloaded.Contains(dest))
		{
			downloaded.Add(dest);
		}
		return;
		IL_0340:
		num2++;
		goto IL_034e;
		IL_0280:
		string depProject = default(string);
		try
		{
			await InstallInternal(depProject, gameVersion, modsDir, seen, downloaded, depth + 1);
		}
		catch (Exception ex)
		{
			Log.Write("Zaleznosc moda " + depProject + ": " + ex.Message);
		}
		goto IL_0340;
		IL_034e:
		if (num2 < array.Length)
		{
			object o = array[num2];
			Dictionary<string, object> dep = Json.Obj(o);
			if (dep != null && string.Equals(Json.Str(dep, "dependency_type"), "required", StringComparison.OrdinalIgnoreCase))
			{
				depProject = Json.Str(dep, "project_id");
				if (!string.IsNullOrEmpty(depProject))
				{
					goto IL_0280;
				}
			}
			goto IL_0340;
		}
		goto IL_0364;
	}

	private static string Sha1File(string path)
	{
		using SHA1 sHA = SHA1.Create();
		using FileStream inputStream = File.OpenRead(path);
		byte[] array = sHA.ComputeHash(inputStream);
		StringBuilder stringBuilder = new StringBuilder(array.Length * 2);
		byte[] array2 = array;
		foreach (byte b in array2)
		{
			stringBuilder.Append(b.ToString("x2", CultureInfo.InvariantCulture));
		}
		return stringBuilder.ToString();
	}
}
