using System;
using System.IO;
using System.Text;

namespace NonClient;

internal static class Log
{
	private static readonly object Gate = new object();

	public static void Write(string message)
	{
		try
		{
			lock (Gate)
			{
				Directory.CreateDirectory(Paths.LogsDir);
				File.AppendAllText(Path.Combine(Paths.LogsDir, "launcher.log"), "[" + DateTime.Now.ToString("yyyy-MM-dd HH:mm:ss") + "] " + message + "\r\n", Encoding.UTF8);
			}
		}
		catch
		{
		}
	}
}
