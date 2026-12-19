using System.Globalization;
using System.IO;
using System.Text;

namespace NonClient;

internal class Config
{
	public string Nick = "Steve";

	public string Version = "1.21.11";

	public int RamMb = 4096;

	public bool ShowConsole;

	public static Config Load()
	{
		Config config = new Config();
		try
		{
			if (File.Exists(Paths.ConfigFile))
			{
				string[] array = File.ReadAllLines(Paths.ConfigFile, Encoding.UTF8);
				string[] array2 = array;
				foreach (string text in array2)
				{
					int num = text.IndexOf('=');
					if (num <= 0)
					{
						continue;
					}
					string text2 = text.Substring(0, num).Trim();
					string text3 = text.Substring(num + 1).Trim();
					if (text2 == "nick" && text3.Length > 0)
					{
						config.Nick = text3;
					}
					else if (text2 == "version" && Paths.IsValidVersionId(text3))
					{
						config.Version = text3;
					}
					else if (text2 == "ram")
					{
						if (int.TryParse(text3, NumberStyles.Integer, CultureInfo.InvariantCulture, out var result))
						{
							config.RamMb = result;
						}
					}
					else if (text2 == "console")
					{
						config.ShowConsole = text3 == "1";
					}
				}
			}
		}
		catch
		{
		}
		if (config.RamMb < 1024)
		{
			config.RamMb = 1024;
		}
		if (config.RamMb > 16384)
		{
			config.RamMb = 16384;
		}
		if (!Paths.IsValidVersionId(config.Version))
		{
			config.Version = "1.21.11";
		}
		return config;
	}

	public void Save()
	{
		try
		{
			string contents = "nick=" + Nick + "\r\nversion=" + Version + "\r\nram=" + RamMb + "\r\nconsole=" + (ShowConsole ? "1" : "0") + "\r\n";
			string directoryName = Path.GetDirectoryName(Paths.ConfigFile);
			if (!string.IsNullOrEmpty(directoryName))
			{
				Directory.CreateDirectory(directoryName);
			}
			File.WriteAllText(Paths.ConfigFile, contents, new UTF8Encoding(encoderShouldEmitUTF8Identifier: false));
		}
		catch
		{
		}
	}
}
