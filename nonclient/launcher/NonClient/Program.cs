using System;
using System.Net;
using System.Windows.Forms;

namespace NonClient;

internal static class Program
{
	[STAThread]
	private static void Main(string[] args)
	{
		ServicePointManager.SecurityProtocol = SecurityProtocolType.Tls12;
		Application.EnableVisualStyles();
		Application.SetCompatibleTextRenderingDefault(false);
		if (args.Length > 0 && args[0] == "--prepare")
		{
			SelfTest.Run(prepare: true, (args.Length > 1) ? args[1] : null);
		}
		else if (args.Length > 0 && args[0] == "--selftest")
		{
			SelfTest.Run(prepare: false, (args.Length > 1) ? args[1] : null);
		}
		else
		{
			Application.Run((Form)(object)new LauncherForm());
		}
	}
}
