using System;
using System.Collections.Generic;
using System.Diagnostics;
using System.Drawing;
using System.Drawing.Drawing2D;
using System.Globalization;
using System.IO;
using System.Runtime.InteropServices;
using System.Threading.Tasks;
using System.Windows.Forms;

namespace NonClient;

/// <summary>Okno "MODY": wyszukiwanie i instalacja modow z Modrinth jednym kliknieciem (z zaleznosciami).</summary>
internal class ModsForm : Form
{
	private const int HeaderH = 64;

	private static readonly string[] ChipNames = { "Popularne", "Wydajność", "Narzędzia", "Wygląd", "Rozgrywka", "Biblioteki" };

	private static readonly string[] ChipCats = { null, "optimization", "utility", "decoration", "game-mechanics", "library" };

	private readonly string version;

	private readonly bool fabricOk;

	private readonly string modsDir;

	private readonly TextBox search;

	private readonly ModList list;

	private readonly Timer debounce;

	private readonly Font fTitle = new Font("Segoe UI Semibold", 16f);

	private readonly Font fSub = new Font("Segoe UI", 9f);

	private readonly Font fTab = new Font("Segoe UI Semibold", 9.5f);

	private readonly Font fChip = new Font("Segoe UI Semibold", 8.5f);

	private int tab;

	private int chip;

	private string status = "";

	private Color statusColor = Theme.Muted;

	private Rectangle closeRect;

	private Rectangle folderRect;

	private readonly Rectangle[] tabRects = new Rectangle[2];

	private readonly Rectangle[] chipRects = new Rectangle[ChipNames.Length];

	private Point mouse;

	private int searchToken;

	[DllImport("user32.dll")]
	private static extern bool ReleaseCapture();

	[DllImport("user32.dll")]
	private static extern IntPtr SendMessage(IntPtr hWnd, int msg, IntPtr wParam, IntPtr lParam);

	[DllImport("user32.dll", CharSet = CharSet.Unicode, EntryPoint = "SendMessageW")]
	private static extern IntPtr SendMessageW(IntPtr hWnd, int msg, IntPtr wParam, string lParam);

	public ModsForm(string gameVersion, bool fabricAvailable)
	{
		version = gameVersion;
		fabricOk = fabricAvailable;
		modsDir = Paths.UserModsDir(gameVersion);
		Text = "NonClient - mody";
		FormBorderStyle = FormBorderStyle.None;
		StartPosition = FormStartPosition.CenterParent;
		ClientSize = new Size(880, 600);
		DoubleBuffered = true;
		BackColor = Theme.Bg2;
		AutoScaleMode = AutoScaleMode.None;
		KeyPreview = true;
		closeRect = new Rectangle(ClientSize.Width - 46, 16, 32, 28);
		search = new TextBox();
		search.BorderStyle = BorderStyle.None;
		search.BackColor = Theme.Input;
		search.ForeColor = Theme.Text;
		search.Font = new Font("Segoe UI", 10.5f);
		search.Bounds = new Rectangle(ClientSize.Width - 24 - 260 + 32, HeaderH + 58, 260 - 44, 22);
		search.TextChanged += delegate
		{
			debounce.Stop();
			debounce.Start();
		};
		search.KeyDown += delegate(object s, KeyEventArgs e)
		{
			if (e.KeyCode == Keys.Return)
			{
				e.SuppressKeyPress = true;
				debounce.Stop();
				Reload();
			}
		};
		Controls.Add(search);
		search.HandleCreated += delegate
		{
			try
			{
				SendMessageW(search.Handle, 5377, (IntPtr)1, "Szukaj modów (np. sodium, iris)");
			}
			catch
			{
			}
		};
		list = new ModList(this);
		list.Bounds = new Rectangle(24, HeaderH + 100, ClientSize.Width - 48, ClientSize.Height - HeaderH - 100 - 48);
		Controls.Add(list);
		debounce = new Timer();
		debounce.Interval = 450;
		debounce.Tick += delegate
		{
			debounce.Stop();
			Reload();
		};
		folderRect = new Rectangle(24, ClientSize.Height - 38, 190, 28);
		Layout();
	}

	protected override void OnShown(EventArgs e)
	{
		base.OnShown(e);
		Reload();
	}

	protected override void OnKeyDown(KeyEventArgs e)
	{
		if (e.KeyCode == Keys.Escape)
		{
			Close();
			return;
		}
		base.OnKeyDown(e);
	}

	private new void Layout()
	{
		int x = 24;
		string[] tabs = { "ODKRYWAJ", "ZAINSTALOWANE" };
		for (int i = 0; i < 2; i++)
		{
			int w = TextRenderer.MeasureText(tabs[i] + " (99)", fTab).Width + 18;
			tabRects[i] = new Rectangle(x, HeaderH + 10, w, 32);
			x += w + 8;
		}
		x = 24;
		for (int i = 0; i < ChipNames.Length; i++)
		{
			int w = TextRenderer.MeasureText(ChipNames[i], fChip).Width + 22;
			chipRects[i] = new Rectangle(x, HeaderH + 56, w, 26);
			x += w + 6;
		}
	}

	public string Version => version;

	public string ModsDir => modsDir;

	public void SetStatus(string text, Color color)
	{
		status = text ?? "";
		statusColor = color;
		Invalidate(new Rectangle(0, ClientSize.Height - 44, ClientSize.Width, 44));
	}

	private async void Reload()
	{
		int token = ++searchToken;
		if (tab == 1)
		{
			search.Visible = false;
			list.ShowInstalled(InstalledIndex.List(modsDir));
			SetStatus(list.Count == 0 ? "Brak zainstalowanych modów dla " + version + "." : "Mody dla " + version + ": " + list.Count, Theme.Muted);
			Invalidate();
			return;
		}
		search.Visible = true;
		Invalidate();
		if (!fabricOk)
		{
			list.ShowMessage("Mody Fabric działają od wersji 1.14. Wybierz nowszą wersję w launcherze.");
			SetStatus("", Theme.Muted);
			return;
		}
		list.ShowMessage("Ładowanie...");
		try
		{
			List<ModSearchResult> res = await Modrinth.SearchPageAsync(search.Text.Trim(), version, ChipCats[chip], 0, 30);
			if (token != searchToken)
			{
				return;
			}
			list.ShowResults(res);
			if (res.Count == 0)
			{
				list.ShowMessage("Nic nie znaleziono dla " + version + ".");
			}
			SetStatus("Źródło: Modrinth • mody instalują się do: data\\mods-user\\" + Paths.SafeName(version), Theme.Muted);
		}
		catch (Exception ex)
		{
			if (token == searchToken)
			{
				list.ShowMessage("Brak połączenia z Modrinth. Sprawdź internet i spróbuj ponownie.");
				SetStatus("Błąd połączenia: " + Short(ex.Message), Theme.Red);
			}
		}
	}

	public async Task<bool> LoadMore(int offset)
	{
		if (tab != 0 || !fabricOk)
		{
			return false;
		}
		int token = searchToken;
		try
		{
			List<ModSearchResult> res = await Modrinth.SearchPageAsync(search.Text.Trim(), version, ChipCats[chip], offset, 30);
			if (token != searchToken)
			{
				return false;
			}
			list.AppendResults(res);
			return res.Count > 0;
		}
		catch
		{
			return false;
		}
	}

	public async void Install(ModSearchResult mod)
	{
		if (mod == null || list.IsBusy(mod.ProjectId))
		{
			return;
		}
		list.SetBusy(mod.ProjectId, true);
		SetStatus("Pobieranie: " + mod.Title + "...", Theme.Accent2);
		try
		{
			List<string> files = await Modrinth.InstallAsync(mod.ProjectId, version, modsDir);
			InstalledIndex.Add(modsDir, mod.ProjectId, mod.Title, files.Count > 0 ? Path.GetFileName(files[files.Count - 1]) : "");
			int deps = Math.Max(0, files.Count - 1);
			SetStatus("Zainstalowano: " + mod.Title + (deps > 0 ? " (+" + deps + " wymagane)" : "") + ". Uruchom grę przyciskiem GRAJ.", Theme.Green);
		}
		catch (Exception ex)
		{
			Log.Write("Instalacja moda " + mod.ProjectId + " nieudana: " + ex);
			SetStatus("Nie udało się zainstalować " + mod.Title + ": " + Short(ex.Message), Theme.Red);
		}
		list.SetBusy(mod.ProjectId, false);
		Invalidate();
	}

	public void Remove(InstalledMod mod)
	{
		try
		{
			string path = Path.Combine(modsDir, mod.FileName);
			if (File.Exists(path))
			{
				File.Delete(path);
			}
			InstalledIndex.Remove(modsDir, mod.FileName);
			SetStatus("Usunięto: " + mod.Title, Theme.Muted);
		}
		catch (Exception ex)
		{
			SetStatus("Nie można usunąć (zamknij grę): " + ex.Message, Theme.Red);
		}
		Reload();
	}

	private static string Short(string s)
	{
		if (string.IsNullOrEmpty(s))
		{
			return "";
		}
		return s.Length > 90 ? s.Substring(0, 90) + "…" : s;
	}

	public bool IsInstalled(string projectId)
	{
		return InstalledIndex.Has(modsDir, projectId);
	}

	protected override void OnPaint(PaintEventArgs e)
	{
		Graphics g = e.Graphics;
		g.SmoothingMode = SmoothingMode.AntiAlias;
		g.TextRenderingHint = System.Drawing.Text.TextRenderingHint.ClearTypeGridFit;
		using (LinearGradientBrush bg = new LinearGradientBrush(ClientRectangle, Theme.Bg2, Theme.Bg1, 90f))
		{
			g.FillRectangle(bg, ClientRectangle);
		}
		using (Pen border = new Pen(Theme.CardBorder))
		{
			g.DrawRectangle(border, 0, 0, ClientSize.Width - 1, ClientSize.Height - 1);
		}
		using (SolidBrush t = new SolidBrush(Theme.Text))
		using (SolidBrush m = new SolidBrush(Theme.Muted))
		{
			g.DrawString("MODY", fTitle, t, 22f, 12f);
			string sub = "Minecraft " + version + (fabricOk ? " • Fabric • z Modrinth" : " • bez Fabric");
			g.DrawString(sub, fSub, m, 25f, 42f);
		}
		bool hc = closeRect.Contains(mouse);
		if (hc)
		{
			using SolidBrush hb = new SolidBrush(Color.FromArgb(200, 60, 60));
			Draw.FillRound(g, hb, closeRect, 6f);
		}
		using (SolidBrush xb = new SolidBrush(Theme.Text))
		{
			Draw.CenterText(g, "✕", fSub, xb, closeRect);
		}
		string[] tabs = { "ODKRYWAJ", "ZAINSTALOWANE (" + InstalledIndex.List(modsDir).Count + ")" };
		for (int i = 0; i < 2; i++)
		{
			Rectangle r = tabRects[i];
			bool on = tab == i;
			bool hover = r.Contains(mouse);
			if (on)
			{
				using LinearGradientBrush ab = new LinearGradientBrush(r, Theme.Accent1, Theme.Accent2, 0f);
				Draw.FillRound(g, ab, r, 6f);
			}
			else
			{
				using SolidBrush cb = new SolidBrush(hover ? Color.FromArgb(26, 36, 56) : Theme.Card);
				Draw.FillRound(g, cb, r, 6f);
			}
			using SolidBrush tb = new SolidBrush(on ? Color.White : Theme.Text);
			Draw.CenterText(g, tabs[i], fTab, tb, r);
		}
		if (tab == 0)
		{
			for (int i = 0; i < ChipNames.Length; i++)
			{
				Rectangle r = chipRects[i];
				bool on = chip == i;
				bool hover = r.Contains(mouse);
				using (SolidBrush cb = new SolidBrush(on ? Color.FromArgb(49, 46, 129) : (hover ? Color.FromArgb(26, 36, 56) : Theme.Card)))
				{
					Draw.FillRound(g, cb, r, 13f);
				}
				if (on)
				{
					using Pen p = new Pen(Theme.Accent1, 1f);
					Draw.StrokeRound(g, p, r, 13f);
				}
				using SolidBrush tb = new SolidBrush(on ? Color.White : Theme.Muted);
				Draw.CenterText(g, ChipNames[i], fChip, tb, r);
			}
			Rectangle sr = new Rectangle(ClientSize.Width - 24 - 260, HeaderH + 52, 260, 34);
			using (SolidBrush ib = new SolidBrush(Theme.Input))
			{
				Draw.FillRound(g, ib, sr, 8f);
			}
			using (Pen ip = new Pen(search.Focused ? Theme.Accent1 : Theme.CardBorder, 1f))
			{
				Draw.StrokeRound(g, ip, sr, 8f);
			}
			using (Pen mp = new Pen(Theme.Muted, 1.6f))
			{
				g.DrawEllipse(mp, sr.X + 11, sr.Y + 10, 10, 10);
				g.DrawLine(mp, sr.X + 19, sr.Y + 18, sr.X + 24, sr.Y + 23);
			}
		}
		bool hf = folderRect.Contains(mouse);
		using (SolidBrush fb = new SolidBrush(hf ? Color.FromArgb(26, 36, 56) : Theme.Card))
		{
			Draw.FillRound(g, fb, folderRect, 6f);
		}
		using (Pen fp = new Pen(hf ? Theme.Accent1 : Theme.CardBorder, 1f))
		{
			Draw.StrokeRound(g, fp, folderRect, 6f);
		}
		using (SolidBrush tb = new SolidBrush(Theme.Text))
		{
			Draw.CenterText(g, "OTWÓRZ FOLDER MODÓW", fChip, tb, folderRect);
		}
		using (SolidBrush sb = new SolidBrush(statusColor))
		{
			RectangleF st = new RectangleF(folderRect.Right + 14, folderRect.Y, ClientSize.Width - folderRect.Right - 38, folderRect.Height);
			using StringFormat sf = new StringFormat { LineAlignment = StringAlignment.Center, Trimming = StringTrimming.EllipsisCharacter, FormatFlags = StringFormatFlags.NoWrap };
			g.DrawString(status, fSub, sb, st, sf);
		}
	}

	protected override void OnMouseMove(MouseEventArgs e)
	{
		base.OnMouseMove(e);
		mouse = e.Location;
		Invalidate();
	}

	protected override void OnMouseLeave(EventArgs e)
	{
		base.OnMouseLeave(e);
		mouse = new Point(-1, -1);
		Invalidate();
	}

	protected override void OnMouseDown(MouseEventArgs e)
	{
		base.OnMouseDown(e);
		if (e.Button == MouseButtons.Left && e.Y < HeaderH && !closeRect.Contains(e.Location))
		{
			try
			{
				ReleaseCapture();
				SendMessage(Handle, 161, (IntPtr)2, IntPtr.Zero);
			}
			catch
			{
			}
		}
	}

	protected override void OnMouseClick(MouseEventArgs e)
	{
		base.OnMouseClick(e);
		if (closeRect.Contains(e.Location))
		{
			Close();
			return;
		}
		if (folderRect.Contains(e.Location))
		{
			try
			{
				Directory.CreateDirectory(modsDir);
				Process.Start("explorer.exe", modsDir);
			}
			catch (Exception ex)
			{
				SetStatus(ex.Message, Theme.Red);
			}
			return;
		}
		for (int i = 0; i < 2; i++)
		{
			if (tabRects[i].Contains(e.Location) && tab != i)
			{
				tab = i;
				Reload();
				return;
			}
		}
		if (tab == 0)
		{
			for (int i = 0; i < ChipNames.Length; i++)
			{
				if (chipRects[i].Contains(e.Location) && chip != i)
				{
					chip = i;
					Reload();
					return;
				}
			}
		}
	}
}

/// <summary>Zainstalowany mod (plik w folderze modow wersji).</summary>
internal class InstalledMod
{
	public string FileName;

	public string Title;

	public string ProjectId;

	public long Size;
}

/// <summary>Indeks zainstalowanych modow: data\mods-user\WERSJA\nonclient-mods.txt (projekt | plik | nazwa).</summary>
internal static class InstalledIndex
{
	private const string FileNameIdx = "nonclient-mods.txt";

	private static List<string[]> Read(string dir)
	{
		List<string[]> list = new List<string[]>();
		try
		{
			string p = Path.Combine(dir, FileNameIdx);
			if (File.Exists(p))
			{
				foreach (string line in File.ReadAllLines(p))
				{
					string[] parts = line.Split('|');
					if (parts.Length >= 3)
					{
						list.Add(parts);
					}
				}
			}
		}
		catch
		{
		}
		return list;
	}

	private static void Write(string dir, List<string[]> rows)
	{
		Directory.CreateDirectory(dir);
		List<string> lines = new List<string>();
		foreach (string[] r in rows)
		{
			lines.Add(string.Join("|", r));
		}
		File.WriteAllLines(Path.Combine(dir, FileNameIdx), lines.ToArray());
	}

	public static void Add(string dir, string projectId, string title, string file)
	{
		List<string[]> rows = Read(dir);
		rows.RemoveAll(r => r[0] == projectId);
		rows.Add(new string[3] { projectId, file ?? "", (title ?? "").Replace("|", "/") });
		Write(dir, rows);
	}

	public static void Remove(string dir, string file)
	{
		List<string[]> rows = Read(dir);
		rows.RemoveAll(r => string.Equals(r[1], file, StringComparison.OrdinalIgnoreCase));
		Write(dir, rows);
	}

	public static bool Has(string dir, string projectId)
	{
		foreach (string[] r in Read(dir))
		{
			if (r[0] == projectId && (r[1].Length == 0 || File.Exists(Path.Combine(dir, r[1]))))
			{
				return true;
			}
		}
		return false;
	}

	public static List<InstalledMod> List(string dir)
	{
		List<InstalledMod> res = new List<InstalledMod>();
		if (!Directory.Exists(dir))
		{
			return res;
		}
		List<string[]> rows = Read(dir);
		string[] files;
		try
		{
			files = Directory.GetFiles(dir, "*.jar");
		}
		catch
		{
			return res;
		}
		Array.Sort(files, StringComparer.OrdinalIgnoreCase);
		foreach (string f in files)
		{
			InstalledMod m = new InstalledMod();
			m.FileName = Path.GetFileName(f);
			m.Title = Path.GetFileNameWithoutExtension(f);
			try
			{
				m.Size = new FileInfo(f).Length;
			}
			catch
			{
			}
			foreach (string[] r in rows)
			{
				if (string.Equals(r[1], m.FileName, StringComparison.OrdinalIgnoreCase))
				{
					m.Title = r[2];
					m.ProjectId = r[0];
				}
			}
			res.Add(m);
		}
		return res;
	}
}

/// <summary>Lista modow rysowana recznie (wyniki Modrinth albo zainstalowane), z przewijaniem kolkiem.</summary>
internal class ModList : Control
{
	private const int RowH = 78;

	private readonly ModsForm owner;

	private readonly List<ModSearchResult> results = new List<ModSearchResult>();

	private List<InstalledMod> installed = new List<InstalledMod>();

	private readonly HashSet<string> busy = new HashSet<string>();

	private readonly Dictionary<string, Image> icons = new Dictionary<string, Image>();

	private readonly HashSet<string> iconLoading = new HashSet<string>();

	private bool showInstalled;

	private string message;

	private int scroll;

	private Point mouse = new Point(-1, -1);

	private bool loadingMore;

	private bool noMore;

	private readonly Font fName = new Font("Segoe UI Semibold", 11f);

	private readonly Font fMeta = new Font("Segoe UI", 8.5f);

	private readonly Font fDesc = new Font("Segoe UI", 9f);

	private readonly Font fBtn = new Font("Segoe UI Semibold", 8.5f);

	private readonly Font fLetter = new Font("Segoe UI Semibold", 16f);

	public ModList(ModsForm owner)
	{
		this.owner = owner;
		DoubleBuffered = true;
		SetStyle(ControlStyles.AllPaintingInWmPaint | ControlStyles.UserPaint | ControlStyles.OptimizedDoubleBuffer | ControlStyles.ResizeRedraw, true);
		BackColor = Theme.Bg2;
	}

	public int Count => showInstalled ? installed.Count : results.Count;

	public void ShowMessage(string text)
	{
		message = text;
		if (!showInstalled)
		{
			results.Clear();
		}
		Invalidate();
	}

	public void ShowResults(List<ModSearchResult> res)
	{
		showInstalled = false;
		message = null;
		results.Clear();
		results.AddRange(res);
		scroll = 0;
		noMore = res.Count < 30;
		Invalidate();
	}

	public void AppendResults(List<ModSearchResult> res)
	{
		HashSet<string> seen = new HashSet<string>();
		foreach (ModSearchResult r in results)
		{
			seen.Add(r.ProjectId);
		}
		foreach (ModSearchResult r in res)
		{
			if (seen.Add(r.ProjectId))
			{
				results.Add(r);
			}
		}
		noMore = res.Count < 30;
		Invalidate();
	}

	public void ShowInstalled(List<InstalledMod> mods)
	{
		showInstalled = true;
		installed = mods;
		message = null;
		scroll = 0;
		Invalidate();
	}

	public bool IsBusy(string id)
	{
		return busy.Contains(id);
	}

	public void SetBusy(string id, bool b)
	{
		if (b)
		{
			busy.Add(id);
		}
		else
		{
			busy.Remove(id);
		}
		Invalidate();
	}

	private int MaxScroll()
	{
		return Math.Max(0, Count * RowH - Height);
	}

	protected override void OnMouseWheel(MouseEventArgs e)
	{
		base.OnMouseWheel(e);
		scroll = Math.Max(0, Math.Min(MaxScroll(), scroll - e.Delta / 120 * 60));
		Invalidate();
		MaybeLoadMore();
	}

	private async void MaybeLoadMore()
	{
		if (showInstalled || loadingMore || noMore || results.Count == 0 || scroll < MaxScroll() - RowH * 2)
		{
			return;
		}
		loadingMore = true;
		bool more = await owner.LoadMore(results.Count);
		if (!more)
		{
			noMore = true;
		}
		loadingMore = false;
	}

	protected override void OnMouseMove(MouseEventArgs e)
	{
		base.OnMouseMove(e);
		mouse = e.Location;
		Invalidate();
	}

	protected override void OnMouseLeave(EventArgs e)
	{
		base.OnMouseLeave(e);
		mouse = new Point(-1, -1);
		Invalidate();
	}

	protected override void OnMouseEnter(EventArgs e)
	{
		base.OnMouseEnter(e);
		Focus();
	}

	private Rectangle ButtonRect(int row)
	{
		int y = row * RowH - scroll;
		return new Rectangle(Width - 12 - 130, y + (RowH - 34) / 2, 130, 34);
	}

	protected override void OnMouseClick(MouseEventArgs e)
	{
		base.OnMouseClick(e);
		for (int i = 0; i < Count; i++)
		{
			if (ButtonRect(i).Contains(e.Location))
			{
				if (showInstalled)
				{
					owner.Remove(installed[i]);
				}
				else if (!owner.IsInstalled(results[i].ProjectId))
				{
					owner.Install(results[i]);
				}
				return;
			}
		}
	}

	private static string FormatDownloads(long d)
	{
		CultureInfo pl = CultureInfo.GetCultureInfo("pl-PL");
		if (d >= 1000000)
		{
			return (d / 1000000.0).ToString("0.#", pl) + " mln pobrań";
		}
		if (d >= 1000)
		{
			return (d / 1000.0).ToString("0.#", pl) + " tys. pobrań";
		}
		return d + " pobrań";
	}

	private Image Icon(ModSearchResult r)
	{
		if (string.IsNullOrEmpty(r.IconUrl))
		{
			return null;
		}
		if (icons.TryGetValue(r.ProjectId, out var img))
		{
			return img;
		}
		if (iconLoading.Add(r.ProjectId))
		{
			LoadIcon(r);
		}
		return null;
	}

	private async void LoadIcon(ModSearchResult r)
	{
		Image img = null;
		try
		{
			string dir = Path.Combine(Paths.CacheDir, "icons");
			string path = Path.Combine(dir, Paths.SafeName(r.ProjectId) + ".img");
			if (!File.Exists(path))
			{
				await Http.Download(r.IconUrl, path, null);
			}
			using (FileStream fs = File.OpenRead(path))
			using (Image src = Image.FromStream(fs))
			{
				Bitmap bmp = new Bitmap(48, 48);
				using (Graphics g = Graphics.FromImage(bmp))
				{
					g.InterpolationMode = InterpolationMode.HighQualityBicubic;
					g.DrawImage(src, 0, 0, 48, 48);
				}
				img = bmp;
			}
		}
		catch
		{
			img = null;
		}
		icons[r.ProjectId] = img;
		Invalidate();
	}

	protected override void OnPaint(PaintEventArgs e)
	{
		Graphics g = e.Graphics;
		g.SmoothingMode = SmoothingMode.AntiAlias;
		g.TextRenderingHint = System.Drawing.Text.TextRenderingHint.ClearTypeGridFit;
		g.Clear(Theme.Bg2);
		if (Count == 0 || message != null)
		{
			using SolidBrush mb = new SolidBrush(Theme.Muted);
			Draw.CenterText(g, message ?? "", fDesc, mb, new RectangleF(0, 0, Width, Math.Min(Height, 200)));
			if (Count == 0)
			{
				return;
			}
		}
		int first = Math.Max(0, scroll / RowH);
		for (int i = first; i < Count; i++)
		{
			int y = i * RowH - scroll;
			if (y > Height)
			{
				break;
			}
			Rectangle row = new Rectangle(0, y + 4, Width - 6, RowH - 8);
			bool hover = row.Contains(mouse);
			using (SolidBrush rb = new SolidBrush(hover ? Color.FromArgb(22, 32, 52) : Theme.Card))
			{
				Draw.FillRound(g, rb, row, 8f);
			}
			Rectangle ic = new Rectangle(row.X + 12, row.Y + (row.Height - 48) / 2, 48, 48);
			string title;
			string meta;
			string desc;
			Image img = null;
			if (showInstalled)
			{
				InstalledMod m = installed[i];
				title = m.Title;
				meta = m.FileName + " • " + (m.Size / 1024) + " KB";
				desc = m.ProjectId != null ? "Zainstalowany z Modrinth" : "Dodany ręcznie do folderu modów";
			}
			else
			{
				ModSearchResult r = results[i];
				title = r.Title;
				meta = "od " + (r.Author ?? "?") + " • " + FormatDownloads(r.Downloads);
				desc = r.Description ?? "";
				img = Icon(r);
			}
			if (img != null)
			{
				using GraphicsPath clip = Draw.Round(ic, 8f);
				Region old = g.Clip;
				g.SetClip(clip, CombineMode.Intersect);
				g.DrawImage(img, ic);
				g.Clip = old;
			}
			else
			{
				using LinearGradientBrush lb = new LinearGradientBrush(ic, Theme.Accent1, Theme.Accent2, 45f);
				Draw.FillRound(g, lb, ic, 8f);
				using SolidBrush wb = new SolidBrush(Color.White);
				Draw.CenterText(g, string.IsNullOrEmpty(title) ? "?" : title.Substring(0, 1).ToUpperInvariant(), fLetter, wb, ic);
			}
			int tx = ic.Right + 14;
			int tw = row.Width - tx - 160;
			using (StringFormat sf = new StringFormat { Trimming = StringTrimming.EllipsisCharacter, FormatFlags = StringFormatFlags.NoWrap })
			{
				using SolidBrush tb = new SolidBrush(Theme.Text);
				g.DrawString(title, fName, tb, new RectangleF(tx, row.Y + 8, tw, 22), sf);
				using SolidBrush mb2 = new SolidBrush(Theme.Accent2);
				g.DrawString(meta, fMeta, mb2, new RectangleF(tx, row.Y + 30, tw, 18), sf);
				using SolidBrush db = new SolidBrush(Theme.Muted);
				g.DrawString(desc, fDesc, db, new RectangleF(tx, row.Y + 47, tw, 18), sf);
			}
			Rectangle br = ButtonRect(i);
			bool hb = br.Contains(mouse);
			string label;
			int kind;
			if (showInstalled)
			{
				label = "USUŃ";
				kind = 3;
			}
			else if (busy.Contains(results[i].ProjectId))
			{
				label = "POBIERANIE...";
				kind = 2;
			}
			else if (owner.IsInstalled(results[i].ProjectId))
			{
				label = "✓ ZAINSTALOWANY";
				kind = 1;
			}
			else
			{
				label = "ZAINSTALUJ";
				kind = 0;
			}
			if (kind == 0)
			{
				Color c1 = hb ? Draw.Lighten(Theme.Accent1, 18) : Theme.Accent1;
				Color c2 = hb ? Draw.Lighten(Theme.Accent2, 18) : Theme.Accent2;
				using LinearGradientBrush ab = new LinearGradientBrush(br, c1, c2, 0f);
				Draw.FillRound(g, ab, br, 6f);
			}
			else
			{
				Color fill = kind == 3 ? (hb ? Color.FromArgb(120, 40, 40) : Color.FromArgb(70, 30, 36)) : Theme.Input;
				Color edge = kind == 1 ? Theme.Green : (kind == 3 ? Theme.Red : Theme.CardBorder);
				using SolidBrush fb = new SolidBrush(fill);
				Draw.FillRound(g, fb, br, 6f);
				using Pen p = new Pen(edge, 1f);
				Draw.StrokeRound(g, p, br, 6f);
			}
			using SolidBrush lbl = new SolidBrush(kind == 1 ? Theme.Green : (kind == 2 ? Theme.Muted : Color.White));
			Draw.CenterText(g, label, fBtn, lbl, br);
		}
		if (MaxScroll() > 0)
		{
			int barH = Math.Max(30, Height * Height / (Count * RowH));
			int barY = (int)((long)(Height - barH) * scroll / MaxScroll());
			using SolidBrush tr = new SolidBrush(Color.FromArgb(30, 255, 255, 255));
			Draw.FillRound(g, tr, new RectangleF(Width - 4, 0, 4, Height), 2f);
			using SolidBrush th = new SolidBrush(Theme.Accent1);
			Draw.FillRound(g, th, new RectangleF(Width - 4, barY, 4, barH), 2f);
		}
	}
}
