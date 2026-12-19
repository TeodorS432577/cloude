using System;
using System.Collections.Generic;
using System.IO;
using System.Text;

namespace NonClient;

internal static class Paths
{
	public static readonly string AppDir = GetAppDir();

	public static readonly string DataDir = Path.Combine(AppDir, "data");

	public static readonly string CacheDir = Path.Combine(DataDir, "cache");

	public static readonly string LibrariesDir = Path.Combine(DataDir, "libraries");

	public static readonly string RuntimeDir = Path.Combine(DataDir, "runtime");

	public static readonly string LogsDir = Path.Combine(DataDir, "logs");

	public static readonly string ModsDir = Path.Combine(DataDir, "mods");

	public static readonly string BackupModsDir = Path.Combine(DataDir, "backup-mods");

	public static readonly string UserModsRoot = Path.Combine(DataDir, "mods-user");

	public static readonly string CleanModsDir = Path.Combine(DataDir, "empty-mods");

	public static readonly string ConfigFile = Path.Combine(AppDir, "config.ini");

	public static readonly string McDir = Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.ApplicationData), ".minecraft");

	public static readonly string McAssets = Path.Combine(McDir, "assets");

	public static readonly string McLibraries = Path.Combine(McDir, "libraries");

	public static readonly string McVersions = Path.Combine(McDir, "versions");

	private static string GetAppDir()
	{
		string environmentVariable = Environment.GetEnvironmentVariable("NONCLIENT_HOME");
		if (!string.IsNullOrEmpty(environmentVariable))
		{
			return environmentVariable.TrimEnd(new char[1] { '\\' });
		}
		string text = AppDomain.CurrentDomain.BaseDirectory.TrimEnd(new char[1] { '\\' });
		if (IsLooseLaunchDir(text))
		{
			string folderPath = Environment.GetFolderPath(Environment.SpecialFolder.ApplicationData);
			if (!string.IsNullOrEmpty(folderPath))
			{
				return Path.Combine(folderPath, "NonClient");
			}
		}
		return text;
	}

	private static bool IsLooseLaunchDir(string dir)
	{
		try
		{
			string a = Path.GetFullPath(dir).TrimEnd(new char[1] { '\\' });
			string folderPath = Environment.GetFolderPath(Environment.SpecialFolder.UserProfile);
			List<string> list = new List<string>();
			list.Add(Environment.GetFolderPath(Environment.SpecialFolder.DesktopDirectory));
			list.Add(Environment.GetFolderPath(Environment.SpecialFolder.Desktop));
			if (!string.IsNullOrEmpty(folderPath))
			{
				list.Add(Path.Combine(folderPath, "Desktop"));
				list.Add(Path.Combine(folderPath, "Downloads"));
			}
			string[] array = new string[3] { "OneDrive", "OneDriveConsumer", "OneDriveCommercial" };
			foreach (string variable in array)
			{
				string environmentVariable = Environment.GetEnvironmentVariable(variable);
				if (!string.IsNullOrEmpty(environmentVariable))
				{
					list.Add(Path.Combine(environmentVariable, "Desktop"));
					list.Add(Path.Combine(environmentVariable, "Downloads"));
				}
			}
			foreach (string item in list)
			{
				if (!string.IsNullOrEmpty(item))
				{
					string b = Path.GetFullPath(item).TrimEnd(new char[1] { '\\' });
					if (string.Equals(a, b, StringComparison.OrdinalIgnoreCase))
					{
						return true;
					}
				}
			}
		}
		catch
		{
		}
		return false;
	}

	public static string NativesDir(string version)
	{
		return Path.Combine(DataDir, "natives", SafeName(version));
	}

	public static string UserModsDir(string version)
	{
		return Path.Combine(UserModsRoot, SafeName(version));
	}

	public static string SafeName(string s)
	{
		if (string.IsNullOrEmpty(s))
		{
			return "default";
		}
		StringBuilder stringBuilder = new StringBuilder(s.Length);
		foreach (char c in s)
		{
			if (char.IsLetterOrDigit(c) || c == '.' || c == '-' || c == '_' || c == '+')
			{
				stringBuilder.Append(c);
			}
			else
			{
				stringBuilder.Append('_');
			}
		}
		if (stringBuilder.Length != 0)
		{
			return stringBuilder.ToString();
		}
		return "default";
	}

	public static bool IsValidVersionId(string s)
	{
		if (string.IsNullOrEmpty(s) || s.Length > 64)
		{
			return false;
		}
		foreach (char c in s)
		{
			if (!char.IsLetterOrDigit(c) && c != '.' && c != '-' && c != '_' && c != '+')
			{
				return false;
			}
		}
		if (s != ".")
		{
			return s != "..";
		}
		return false;
	}

	public static void Ensure()
	{
		Directory.CreateDirectory(DataDir);
		Directory.CreateDirectory(CacheDir);
		Directory.CreateDirectory(LibrariesDir);
		Directory.CreateDirectory(LogsDir);
		Directory.CreateDirectory(ModsDir);
		Directory.CreateDirectory(BackupModsDir);
		Directory.CreateDirectory(CleanModsDir);
		Directory.CreateDirectory(McDir);
	}
}
