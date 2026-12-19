using System;
using System.IO;
using System.Net;
using System.Net.Http;
using System.Threading.Tasks;

namespace NonClient;

internal static class Http
{
	public static readonly HttpClient Client;

	static Http()
	{
		Client = new HttpClient(new HttpClientHandler
		{
			AutomaticDecompression = (DecompressionMethods.GZip | DecompressionMethods.Deflate)
		});
		Client.Timeout = TimeSpan.FromMinutes(30.0);
		Client.DefaultRequestHeaders.UserAgent.ParseAdd("NonClient/1.0");
	}

	public static async Task<string> GetString(string url)
	{
		using HttpResponseMessage resp = await Client.GetAsync(url);
		resp.EnsureSuccessStatusCode();
		return await resp.Content.ReadAsStringAsync();
	}

	public static async Task Download(string url, string path, IProgress<long> progress)
	{
		Directory.CreateDirectory(Path.GetDirectoryName(path));
		string tmp = path + ".part";
		try
		{
			using (HttpResponseMessage resp = await Client.GetAsync(url, HttpCompletionOption.ResponseHeadersRead))
			{
				resp.EnsureSuccessStatusCode();
				using Stream input = await resp.Content.ReadAsStreamAsync();
				using FileStream output = new FileStream(tmp, FileMode.Create, FileAccess.Write, FileShare.None, 81920, useAsync: true);
				byte[] buffer = new byte[81920];
				long total = 0L;
				while (true)
				{
					int num;
					int read = (num = await input.ReadAsync(buffer, 0, buffer.Length));
					if (num <= 0)
					{
						break;
					}
					await output.WriteAsync(buffer, 0, read);
					total += read;
					progress?.Report(total);
				}
			}
			if (File.Exists(path))
			{
				File.Delete(path);
			}
			File.Move(tmp, path);
		}
		catch
		{
			try
			{
				if (File.Exists(tmp))
				{
					File.Delete(tmp);
				}
			}
			catch
			{
			}
			throw;
		}
	}
}
