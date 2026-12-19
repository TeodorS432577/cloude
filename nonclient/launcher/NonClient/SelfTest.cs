using System;
using System.IO;
using System.Text;

namespace NonClient;

public static class SelfTest
{
	public static void Run(bool prepare, string versionOverride)
	{
		Paths.Ensure();
		string path = Path.Combine(Paths.LogsDir, prepare ? "prepare.txt" : "selftest.txt");
		try
		{
			Config config = Config.Load();
			if (!string.IsNullOrEmpty(versionOverride) && Paths.IsValidVersionId(versionOverride))
			{
				config.Version = versionOverride;
			}
			Installer installer = new Installer(config);
			LaunchPlan result = installer.PrepareAsync(null).GetAwaiter().GetResult();
			StringBuilder stringBuilder = new StringBuilder();
			stringBuilder.AppendLine("OK");
			stringBuilder.AppendLine("Version: " + installer.GameVersion);
			stringBuilder.AppendLine("Java: " + result.Java);
			stringBuilder.AppendLine("WorkDir: " + result.WorkingDir);
			stringBuilder.AppendLine("Args length: " + result.Arguments.Length);
			stringBuilder.AppendLine();
			stringBuilder.AppendLine(result.Arguments);
			File.WriteAllText(path, stringBuilder.ToString(), new UTF8Encoding(encoderShouldEmitUTF8Identifier: false));
		}
		catch (Exception ex)
		{
			try
			{
				File.WriteAllText(path, "ERROR: " + ex, new UTF8Encoding(encoderShouldEmitUTF8Identifier: false));
			}
			catch
			{
			}
		}
	}
}
