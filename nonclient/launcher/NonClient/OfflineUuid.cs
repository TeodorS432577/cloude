using System.Globalization;
using System.Security.Cryptography;
using System.Text;

namespace NonClient;

internal static class OfflineUuid
{
	public static string For(string name)
	{
		using MD5 mD = MD5.Create();
		byte[] array = mD.ComputeHash(Encoding.UTF8.GetBytes("OfflinePlayer:" + name));
		array[6] = (byte)((array[6] & 0xFu) | 0x30u);
		array[8] = (byte)((array[8] & 0x3Fu) | 0x80u);
		StringBuilder stringBuilder = new StringBuilder(32);
		byte[] array2 = array;
		foreach (byte b in array2)
		{
			stringBuilder.Append(b.ToString("x2", CultureInfo.InvariantCulture));
		}
		string text = stringBuilder.ToString();
		return text.Substring(0, 8) + "-" + text.Substring(8, 4) + "-" + text.Substring(12, 4) + "-" + text.Substring(16, 4) + "-" + text.Substring(20, 12);
	}
}
