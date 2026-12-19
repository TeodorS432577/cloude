using System;
using System.Collections.Generic;
using System.IO;
using System.Text;
using System.Threading;
using System.Threading.Tasks;

namespace NonClient;

internal static class VersionCatalog
{
	private static readonly SemaphoreSlim FetchGate = new SemaphoreSlim(1, 1);

	public static string ManifestFile => Path.Combine(Paths.CacheDir, "version_manifest_v2.json");

	public static bool IsLunarSupported(VersionEntry e)
	{
		if (e == null || string.IsNullOrEmpty(e.Id))
		{
			return false;
		}
		if (e.Type != "release")
		{
			return false;
		}
		string id = e.Id;
		for (int i = 0; i < id.Length; i++)
		{
			switch (id[i])
			{
			case '.':
			case '0':
			case '1':
			case '2':
			case '3':
			case '4':
			case '5':
			case '6':
			case '7':
			case '8':
			case '9':
				continue;
			}
			return false;
		}
		switch (id)
		{
		case "1.7.10":
		case "1.8.9":
		case "1.12.2":
			return true;
		default:
		{
			string[] array = id.Split(new char[1] { '.' });
			if (array.Length < 2)
			{
				return false;
			}
			if (!int.TryParse(array[0], out var result) || !int.TryParse(array[1], out var result2))
			{
				return false;
			}
			if (result >= 26)
			{
				return true;
			}
			if (result == 1)
			{
				return result2 >= 16;
			}
			return false;
		}
		}
	}

	public static List<VersionEntry> ParseManifest(string json)
	{
		List<VersionEntry> list = new List<VersionEntry>();
		try
		{
			Dictionary<string, object> d = Json.Parse(json);
			object[] array = Json.Arr(Json.Get(d, "versions"));
			if (array != null)
			{
				object[] array2 = array;
				foreach (object o in array2)
				{
					Dictionary<string, object> dictionary = Json.Obj(o);
					if (dictionary != null)
					{
						VersionEntry versionEntry = new VersionEntry();
						versionEntry.Id = Json.Str(dictionary, "id");
						versionEntry.Type = Json.Str(dictionary, "type");
						versionEntry.ReleaseTime = Json.Str(dictionary, "releaseTime");
						versionEntry.Url = Json.Str(dictionary, "url");
						if (!string.IsNullOrEmpty(versionEntry.Id) && !string.IsNullOrEmpty(versionEntry.Url) && Paths.IsValidVersionId(versionEntry.Id) && IsLunarSupported(versionEntry))
						{
							list.Add(versionEntry);
						}
					}
				}
			}
		}
		catch
		{
		}
		return list;
	}

	public static List<VersionEntry> LoadCached()
	{
		try
		{
			if (File.Exists(ManifestFile))
			{
				return ParseManifest(File.ReadAllText(ManifestFile, Encoding.UTF8));
			}
		}
		catch
		{
		}
		return new List<VersionEntry>();
	}

	public static async Task<List<VersionEntry>> FetchAsync()
	{
		await FetchGate.WaitAsync();
		try
		{
			string json = await Http.GetString("https://piston-meta.mojang.com/mc/game/version_manifest_v2.json");
			List<VersionEntry> list = ParseManifest(json);
			if (list.Count == 0)
			{
				throw new Exception("Pusta lista wersji Minecraft.");
			}
			Directory.CreateDirectory(Paths.CacheDir);
			File.WriteAllText(ManifestFile, json, new UTF8Encoding(encoderShouldEmitUTF8Identifier: false));
			return list;
		}
		finally
		{
			FetchGate.Release();
		}
	}
}
