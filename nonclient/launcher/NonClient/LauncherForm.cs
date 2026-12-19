using System;
using System.Collections.Generic;
using System.ComponentModel;
using System.Diagnostics;
using System.Drawing;
using System.Drawing.Drawing2D;
using System.Drawing.Text;
using System.IO;
using System.Runtime.InteropServices;
using System.Text;
using System.Threading.Tasks;
using System.Windows.Forms;

namespace NonClient;

public class LauncherForm : Form
{
	private class Snow
	{
		public float X;

		public float Y;

		public float R;

		public float Speed;

		public int Alpha;
	}

	private Config cfg;

	private TextBox nickBox;

	private ComboBox versionBox;

	private NCButton playBtn;

	private NCButton settingsBtn;

	private NCButton modsBtn;

	private NCButton folderBtn;

	private NCProgress progress;

	private Timer snowTimer;

	private List<Snow> snow = new List<Snow>();

	private List<VersionEntry> versions = new List<VersionEntry>();

	private Random rnd = new Random();

	private string status = "Gotowy do gry";

	private Color statusColor = Theme.Muted;

	private string versionNote = "";

	private Color versionNoteColor = Theme.Muted;

	private bool busy;

	private bool loadingVersions;

	private bool offlineNote;

	private bool suppressVersionSave;

	private Process game;

	private int hoverTop;

	private Rectangle minRect;

	private Rectangle closeRect;

	private Rectangle cardRect;

	private Rectangle inputRect;

	private Font fTitle;

	private Font fSub;

	private Font fLabel;

	private Font fStatus;

	private Font fSmall;

	private Font fBrand;

	private Font fLogo;

	private Font fTop;

	private Font fMini;

	[DllImport("user32.dll")]
	private static extern bool ReleaseCapture();

	[DllImport("user32.dll")]
	private static extern IntPtr SendMessage(IntPtr hWnd, int msg, IntPtr wParam, IntPtr lParam);

	[DllImport("dwmapi.dll")]
	private static extern int DwmSetWindowAttribute(IntPtr hwnd, int attr, ref int value, int size);

	public LauncherForm()
	{
		//IL_00d1: Unknown result type (might be due to invalid IL or missing references)
		//IL_00db: Expected O, but got Unknown
		//IL_00e6: Unknown result type (might be due to invalid IL or missing references)
		//IL_00f0: Expected O, but got Unknown
		//IL_00fb: Unknown result type (might be due to invalid IL or missing references)
		//IL_0105: Expected O, but got Unknown
		//IL_0110: Unknown result type (might be due to invalid IL or missing references)
		//IL_011a: Expected O, but got Unknown
		//IL_0125: Unknown result type (might be due to invalid IL or missing references)
		//IL_012f: Expected O, but got Unknown
		//IL_013a: Unknown result type (might be due to invalid IL or missing references)
		//IL_0144: Expected O, but got Unknown
		//IL_0150: Unknown result type (might be due to invalid IL or missing references)
		//IL_015a: Expected O, but got Unknown
		//IL_0165: Unknown result type (might be due to invalid IL or missing references)
		//IL_016f: Expected O, but got Unknown
		//IL_017b: Unknown result type (might be due to invalid IL or missing references)
		//IL_0185: Expected O, but got Unknown
		//IL_0198: Unknown result type (might be due to invalid IL or missing references)
		//IL_01a2: Expected O, but got Unknown
		cfg = Config.Load();
		this.Text = "NonClient";
		this.FormBorderStyle = (FormBorderStyle)0;
		this.StartPosition = (FormStartPosition)1;
		this.ClientSize = new Size(1000, 640);
		this.DoubleBuffered = true;
		this.SetStyle((ControlStyles)139266, true);
		this.BackColor = Theme.Bg1;
		this.AutoScaleMode = (AutoScaleMode)0;
		try
		{
			this.Icon = Icon.ExtractAssociatedIcon(Application.ExecutablePath);
		}
		catch
		{
		}
		fTitle = new Font("Segoe UI Semibold", 27f);
		fSub = new Font("Segoe UI", 8.5f);
		fLabel = new Font("Segoe UI Semibold", 8f);
		fStatus = new Font("Segoe UI", 9.5f);
		fSmall = new Font("Segoe UI", 8.5f);
		fBrand = new Font("Segoe UI Semibold", 12f);
		fLogo = new Font("Segoe UI", 32f, (FontStyle)1);
		fTop = new Font("Segoe UI", 11f);
		fMini = new Font("Segoe UI", 13f, (FontStyle)1);
		BuildUi();
		LoadVersions();
		MakeSnow();
		snowTimer = new Timer();
		snowTimer.Interval = 40;
		snowTimer.Tick += SnowTick;
		snowTimer.Start();
	}

	private void BuildUi()
	{
		//IL_00a3: Unknown result type (might be due to invalid IL or missing references)
		//IL_00ad: Expected O, but got Unknown
		//IL_0137: Unknown result type (might be due to invalid IL or missing references)
		//IL_0141: Expected O, but got Unknown
		//IL_0190: Unknown result type (might be due to invalid IL or missing references)
		//IL_019a: Expected O, but got Unknown
		//IL_01c3: Unknown result type (might be due to invalid IL or missing references)
		//IL_01cd: Expected O, but got Unknown
		//IL_0209: Unknown result type (might be due to invalid IL or missing references)
		//IL_0213: Expected O, but got Unknown
		//IL_02a0: Unknown result type (might be due to invalid IL or missing references)
		//IL_02aa: Expected O, but got Unknown
		//IL_02f2: Unknown result type (might be due to invalid IL or missing references)
		//IL_02fc: Expected O, but got Unknown
		//IL_0385: Unknown result type (might be due to invalid IL or missing references)
		//IL_038f: Expected O, but got Unknown
		//IL_0418: Unknown result type (might be due to invalid IL or missing references)
		//IL_0422: Expected O, but got Unknown
		cardRect = new Rectangle((this.ClientSize.Width - 440) / 2, 76, 440, 480);
		inputRect = new Rectangle(cardRect.X + 40, cardRect.Y + 256, 360, 44);
		minRect = new Rectangle(this.ClientSize.Width - 84, 14, 32, 28);
		closeRect = new Rectangle(this.ClientSize.Width - 46, 14, 32, 28);
		versionBox = new ComboBox();
		versionBox.DropDownStyle = (ComboBoxStyle)2;
		versionBox.FlatStyle = (FlatStyle)0;
		versionBox.DrawMode = (DrawMode)1;
		versionBox.ItemHeight = 24;
		versionBox.IntegralHeight = false;
		versionBox.MaxDropDownItems = 14;
		versionBox.DropDownHeight = 336;
		((Control)versionBox).BackColor = Theme.Input;
		((Control)versionBox).ForeColor = Theme.Text;
		((Control)versionBox).Font = new Font("Segoe UI", 10f);
		((Control)versionBox).Bounds = new Rectangle(cardRect.X + 40, cardRect.Y + 180, 360, 30);
		((Control)versionBox).TabStop = false;
		versionBox.DrawItem += new DrawItemEventHandler(VersionDrawItem);
		versionBox.SelectedIndexChanged += delegate
		{
			if (versionBox.SelectedItem is VersionEntry versionEntry)
			{
				cfg.Version = versionEntry.Id;
				UpdateVersionNote();
				if (!suppressVersionSave)
				{
					cfg.Save();
				}
				this.Invalidate();
			}
		};
		versionBox.DropDown += delegate
		{
			this.BeginInvoke((Action)OpenVersionPicker);
		};
		this.Controls.Add((Control)(object)versionBox);
		nickBox = new TextBox();
		((TextBoxBase)nickBox).BorderStyle = (BorderStyle)0;
		((Control)nickBox).BackColor = Theme.Input;
		((Control)nickBox).ForeColor = Theme.Text;
		((Control)nickBox).Font = new Font("Segoe UI", 11f);
		((Control)nickBox).Bounds = new Rectangle(inputRect.X + 14, inputRect.Y + 10, inputRect.Width - 28, 24);
		((Control)nickBox).Text = cfg.Nick;
		((Control)nickBox).GotFocus += delegate
		{
			this.Invalidate();
		};
		((Control)nickBox).LostFocus += delegate
		{
			this.Invalidate();
		};
		((Control)nickBox).KeyDown += (KeyEventHandler)delegate(object s, KeyEventArgs e)
		{
			//IL_0001: Unknown result type (might be due to invalid IL or missing references)
			//IL_0008: Invalid comparison between Unknown and I4
			if ((int)e.KeyCode == 13)
			{
				e.SuppressKeyPress = true;
				PlayClick(null, EventArgs.Empty);
			}
		};
		this.Controls.Add((Control)(object)nickBox);
		playBtn = new NCButton();
		playBtn.Accent = true;
		((Control)playBtn).Text = "GRAJ";
		((Control)playBtn).Font = new Font("Segoe UI Semibold", 12f);
		((Control)playBtn).Bounds = new Rectangle(cardRect.X + 40, cardRect.Y + 314, 360, 48);
		((Control)playBtn).Click += PlayClick;
		this.Controls.Add((Control)(object)playBtn);
		settingsBtn = new NCButton();
		((Control)settingsBtn).Text = "USTAWIENIA";
		((Control)settingsBtn).Font = new Font("Segoe UI Semibold", 8.5f);
		((Control)settingsBtn).Bounds = new Rectangle(cardRect.X + 164, cardRect.Y + 372, 112, 36);
		((Control)settingsBtn).Click += SettingsClick;
		this.Controls.Add((Control)(object)settingsBtn);
		folderBtn = new NCButton();
		((Control)folderBtn).Text = "FOLDER GRY";
		((Control)folderBtn).Font = new Font("Segoe UI Semibold", 8.5f);
		((Control)folderBtn).Bounds = new Rectangle(cardRect.X + 288, cardRect.Y + 372, 112, 36);
		((Control)folderBtn).Click += FolderClick;
		this.Controls.Add((Control)(object)folderBtn);
		modsBtn = new NCButton();
		((Control)modsBtn).Text = "MODY";
		((Control)modsBtn).Font = new Font("Segoe UI Semibold", 8.5f);
		((Control)modsBtn).Bounds = new Rectangle(cardRect.X + 40, cardRect.Y + 372, 112, 36);
		((Control)modsBtn).Click += ModsClick;
		((Control)this).Controls.Add((Control)(object)modsBtn);
		progress = new NCProgress();
		((Control)progress).Bounds = new Rectangle(cardRect.X + 40, cardRect.Y + 450, 360, 6);
		((Control)progress).Visible = false;
		this.Controls.Add((Control)(object)progress);
	}

	private void VersionDrawItem(object sender, DrawItemEventArgs e)
	{
		//IL_0023: Unknown result type (might be due to invalid IL or missing references)
		//IL_0029: Unknown result type (might be due to invalid IL or missing references)
		//IL_002b: Invalid comparison between Unknown and I4
		//IL_0048: Unknown result type (might be due to invalid IL or missing references)
		//IL_004e: Expected O, but got Unknown
		//IL_00f8: Unknown result type (might be due to invalid IL or missing references)
		//IL_00ff: Expected O, but got Unknown
		//IL_00ff: Unknown result type (might be due to invalid IL or missing references)
		//IL_0106: Expected O, but got Unknown
		if (e.Index < 0 || e.Index >= versionBox.Items.Count)
		{
			return;
		}
		Color color = ((((int)e.State & 1) == 1) ? Color.FromArgb(49, 46, 129) : Theme.Input);
		SolidBrush val = new SolidBrush(color);
		try
		{
			e.Graphics.FillRectangle((Brush)(object)val, e.Bounds);
		}
		finally
		{
			((IDisposable)val)?.Dispose();
		}
		VersionEntry versionEntry = versionBox.Items[e.Index] as VersionEntry;
		string text = ((versionEntry != null) ? versionEntry.ToString() : Convert.ToString(versionBox.Items[e.Index]));
		Color color2 = (((Control)versionBox).Enabled ? Theme.Text : Theme.Muted);
		if (versionEntry != null && Installer.HasHud(versionEntry.Id))
		{
			color2 = (((Control)versionBox).Enabled ? Theme.Green : Theme.Muted);
		}
		SolidBrush val2 = new SolidBrush(color2);
		try
		{
			StringFormat val3 = new StringFormat();
			try
			{
				val3.LineAlignment = (StringAlignment)1;
				val3.Trimming = (StringTrimming)3;
				val3.FormatFlags = (StringFormatFlags)4096;
				e.Graphics.DrawString(text, ((Control)versionBox).Font, (Brush)(object)val2, new RectangleF(e.Bounds.X + 8, e.Bounds.Y, e.Bounds.Width - 12, e.Bounds.Height), val3);
			}
			finally
			{
				((IDisposable)val3)?.Dispose();
			}
		}
		finally
		{
			((IDisposable)val2)?.Dispose();
		}
	}

	private void LoadVersions()
	{
		versions = VersionCatalog.LoadCached();
		bool flag = versions.Count > 0;
		if (!flag)
		{
			versions = BuiltinVersions();
		}
		PopulateVersions();
		loadingVersions = !flag;
		UpdateVersionNote();
		this.Invalidate();
		Task.Run(async delegate
		{
			try
			{
				List<VersionEntry> fresh = await VersionCatalog.FetchAsync();
				this.BeginInvoke((Delegate)(Action)delegate
				{
					loadingVersions = false;
					offlineNote = false;
					if (fresh != null && fresh.Count > 0)
					{
						versions = fresh;
						PopulateVersions();
						this.Invalidate();
					}
				});
			}
			catch (Exception ex)
			{
				Log.Write("Lista wersji (offline): " + ex.Message);
				try
				{
					this.BeginInvoke((Delegate)(Action)delegate
					{
						loadingVersions = false;
						offlineNote = true;
						UpdateVersionNote();
						this.Invalidate();
					});
				}
				catch
				{
				}
			}
		});
	}

	private static List<VersionEntry> BuiltinVersions()
	{
		string[,] array = new string[45, 3]
		{
			{ "26.4.1", "release", "2026-12-17T14:36:40+00:00" },
			{ "26.4", "release", "2026-12-08T09:55:40+00:00" },
			{ "26.3", "release", "2026-09-15T11:23:02+00:00" },
			{ "26.2", "release", "2026-06-16T12:03:33+00:00" },
			{ "26.1.2", "release", "2026-04-09T10:12:23+00:00" },
			{ "26.1.1", "release", "2026-04-01T09:06:36+00:00" },
			{ "26.1", "release", "2026-03-24T12:11:04+00:00" },
			{ "1.21.11", "release", "2025-12-09T12:23:30+00:00" },
			{ "1.21.10", "release", "2025-10-07T09:17:23+00:00" },
			{ "1.21.9", "release", "2025-09-30T11:58:43+00:00" },
			{ "1.21.8", "release", "2025-07-17T12:04:02+00:00" },
			{ "1.21.7", "release", "2025-06-30T09:32:16+00:00" },
			{ "1.21.6", "release", "2025-06-17T11:10:28+00:00" },
			{ "1.21.5", "release", "2025-03-25T12:14:58+00:00" },
			{ "1.21.4", "release", "2024-12-03T10:12:57+00:00" },
			{ "1.21.3", "release", "2024-10-23T12:28:00+00:00" },
			{ "1.21.2", "release", "2024-10-22T09:58:55+00:00" },
			{ "1.21.1", "release", "2024-08-08T12:24:45+00:00" },
			{ "1.21", "release", "2024-06-13T08:24:03+00:00" },
			{ "1.20.6", "release", "2024-04-29T12:40:45+00:00" },
			{ "1.20.5", "release", "2024-04-23T11:54:12+00:00" },
			{ "1.20.4", "release", "2023-12-07T12:56:20+00:00" },
			{ "1.20.3", "release", "2023-12-04T12:10:32+00:00" },
			{ "1.20.2", "release", "2023-09-20T09:02:57+00:00" },
			{ "1.20.1", "release", "2023-06-12T13:25:51+00:00" },
			{ "1.20", "release", "2023-06-02T08:36:17+00:00" },
			{ "1.19.4", "release", "2023-03-14T12:56:18+00:00" },
			{ "1.19.3", "release", "2022-12-07T08:17:18+00:00" },
			{ "1.19.2", "release", "2022-08-05T11:57:05+00:00" },
			{ "1.19.1", "release", "2022-07-27T09:25:33+00:00" },
			{ "1.19", "release", "2022-06-07T09:42:18+00:00" },
			{ "1.18.2", "release", "2022-02-28T10:42:45+00:00" },
			{ "1.18.1", "release", "2021-12-10T08:23:00+00:00" },
			{ "1.18", "release", "2021-11-30T09:16:29+00:00" },
			{ "1.17.1", "release", "2021-07-06T12:01:34+00:00" },
			{ "1.17", "release", "2021-06-08T11:00:40+00:00" },
			{ "1.16.5", "release", "2021-01-14T16:05:32+00:00" },
			{ "1.16.4", "release", "2020-10-29T15:49:37+00:00" },
			{ "1.16.3", "release", "2020-09-10T13:42:37+00:00" },
			{ "1.16.2", "release", "2020-08-11T10:13:46+00:00" },
			{ "1.16.1", "release", "2020-06-24T10:31:40+00:00" },
			{ "1.16", "release", "2020-06-23T16:20:52+00:00" },
			{ "1.12.2", "release", "2017-09-18T08:39:46+00:00" },
			{ "1.8.9", "release", "2015-12-03T09:24:39+00:00" },
			{ "1.7.10", "release", "2014-05-14T17:29:23+00:00" }
		};
		List<VersionEntry> list = new List<VersionEntry>();
		for (int i = 0; i < array.GetLength(0); i++)
		{
			VersionEntry versionEntry = new VersionEntry();
			versionEntry.Id = array[i, 0];
			versionEntry.Type = array[i, 1];
			versionEntry.ReleaseTime = array[i, 2];
			list.Add(versionEntry);
		}
		return list;
	}

	private void PopulateVersions()
	{
		if (versionBox == null)
		{
			return;
		}
		suppressVersionSave = true;
		bool flag = false;
		versionBox.BeginUpdate();
		try
		{
			versionBox.Items.Clear();
			int num = -1;
			for (int i = 0; i < versions.Count; i++)
			{
				versionBox.Items.Add((object)versions[i]);
				if (versions[i].Id == cfg.Version)
				{
					num = i;
				}
			}
			if (num < 0)
			{
				cfg.Version = "1.21.11";
				flag = true;
				for (int j = 0; j < versions.Count; j++)
				{
					if (versions[j].Id == cfg.Version)
					{
						num = j;
						break;
					}
				}
				if (num < 0)
				{
					VersionEntry versionEntry = new VersionEntry();
					versionEntry.Id = "1.21.11";
					versionEntry.Type = "release";
					versionEntry.ReleaseTime = "2025-12-09T12:23:30+00:00";
					versions.Insert(0, versionEntry);
					versionBox.Items.Insert(0, (object)versionEntry);
					num = 0;
				}
			}
			((ListControl)versionBox).SelectedIndex = num;
		}
		finally
		{
			versionBox.EndUpdate();
			suppressVersionSave = false;
		}
		if (flag)
		{
			try
			{
				cfg.Save();
			}
			catch
			{
			}
		}
		UpdateVersionNote();
	}

	private void UpdateVersionNote()
	{
		VersionEntry versionEntry = ((versionBox != null) ? (versionBox.SelectedItem as VersionEntry) : null);
		string versionId = ((versionEntry != null) ? versionEntry.Id : cfg.Version);
		if (Installer.HasHud(versionId))
		{
			versionNote = "Fabric + HUD NonClient (minimapa, waypointy, HUD)";
			versionNoteColor = Theme.Green;
		}
		else if (versionEntry != null && Installer.IsFabricCandidate(versionEntry))
		{
			versionNote = "Fabric Loader - bez moda HUD NonClient";
			versionNoteColor = Theme.Accent2;
		}
		else
		{
			versionNote = "Vanilla - bez Fabric i bez moda HUD";
			versionNoteColor = Theme.Muted;
		}
		if (loadingVersions)
		{
			versionNote = "Pobieranie listy wersji z Mojang...";
			versionNoteColor = Theme.Muted;
		}
		if (offlineNote)
		{
			versionNote = "Brak internetu - lista wersji z pamieci";
			versionNoteColor = Theme.Muted;
		}
	}

	private string ShortMode()
	{
		VersionEntry versionEntry = ((versionBox != null) ? (versionBox.SelectedItem as VersionEntry) : null);
		string versionId = ((versionEntry != null) ? versionEntry.Id : cfg.Version);
		if (Installer.HasHud(versionId))
		{
			return "Fabric + HUD";
		}
		if (versionEntry != null && Installer.IsFabricCandidate(versionEntry))
		{
			return "Fabric (bez HUD)";
		}
		return "Vanilla (bez HUD)";
	}

	protected override void OnHandleCreated(EventArgs e)
	{
		base.OnHandleCreated(e);
		try
		{
			int value = 2;
			DwmSetWindowAttribute(this.Handle, 33, ref value, 4);
		}
		catch
		{
		}
	}

	protected override void OnPaintBackground(PaintEventArgs e)
	{
	}

	protected override void OnPaint(PaintEventArgs e)
	{
		//IL_0037: Unknown result type (might be due to invalid IL or missing references)
		//IL_003d: Expected O, but got Unknown
		//IL_009b: Unknown result type (might be due to invalid IL or missing references)
		//IL_00a2: Expected O, but got Unknown
		//IL_00f5: Unknown result type (might be due to invalid IL or missing references)
		//IL_00fc: Expected O, but got Unknown
		//IL_01ab: Unknown result type (might be due to invalid IL or missing references)
		//IL_01b2: Expected O, but got Unknown
		//IL_01e3: Unknown result type (might be due to invalid IL or missing references)
		//IL_01ea: Expected O, but got Unknown
		//IL_021a: Unknown result type (might be due to invalid IL or missing references)
		//IL_0221: Expected O, but got Unknown
		//IL_02a8: Unknown result type (might be due to invalid IL or missing references)
		//IL_02af: Expected O, but got Unknown
		//IL_02d4: Unknown result type (might be due to invalid IL or missing references)
		//IL_02db: Expected O, but got Unknown
		//IL_0314: Unknown result type (might be due to invalid IL or missing references)
		//IL_031b: Expected O, but got Unknown
		//IL_0343: Unknown result type (might be due to invalid IL or missing references)
		//IL_034a: Expected O, but got Unknown
		//IL_03a1: Unknown result type (might be due to invalid IL or missing references)
		//IL_03a8: Expected O, but got Unknown
		//IL_0402: Unknown result type (might be due to invalid IL or missing references)
		//IL_0409: Expected O, but got Unknown
		//IL_0479: Unknown result type (might be due to invalid IL or missing references)
		//IL_0480: Expected O, but got Unknown
		//IL_04e9: Unknown result type (might be due to invalid IL or missing references)
		//IL_04f0: Expected O, but got Unknown
		//IL_0541: Unknown result type (might be due to invalid IL or missing references)
		//IL_0548: Expected O, but got Unknown
		//IL_05a9: Unknown result type (might be due to invalid IL or missing references)
		//IL_05b0: Expected O, but got Unknown
		//IL_0607: Unknown result type (might be due to invalid IL or missing references)
		//IL_060e: Expected O, but got Unknown
		//IL_0652: Unknown result type (might be due to invalid IL or missing references)
		//IL_0659: Expected O, but got Unknown
		//IL_0685: Unknown result type (might be due to invalid IL or missing references)
		//IL_068c: Expected O, but got Unknown
		//IL_06ed: Unknown result type (might be due to invalid IL or missing references)
		//IL_06f4: Expected O, but got Unknown
		//IL_0740: Unknown result type (might be due to invalid IL or missing references)
		//IL_0747: Expected O, but got Unknown
		//IL_07d9: Unknown result type (might be due to invalid IL or missing references)
		//IL_07e0: Expected O, but got Unknown
		//IL_080b: Unknown result type (might be due to invalid IL or missing references)
		//IL_0812: Expected O, but got Unknown
		//IL_083f: Unknown result type (might be due to invalid IL or missing references)
		//IL_0846: Expected O, but got Unknown
		//IL_0876: Unknown result type (might be due to invalid IL or missing references)
		//IL_087d: Expected O, but got Unknown
		//IL_08ee: Unknown result type (might be due to invalid IL or missing references)
		//IL_08f5: Expected O, but got Unknown
		Graphics graphics = e.Graphics;
		graphics.SmoothingMode = (SmoothingMode)4;
		graphics.TextRenderingHint = (TextRenderingHint)3;
		LinearGradientBrush val = new LinearGradientBrush(new Rectangle(0, 0, this.Width, this.Height), Theme.Bg1, Theme.Bg2, 90f);
		try
		{
			graphics.FillRectangle((Brush)(object)val, this.ClientRectangle);
		}
		finally
		{
			((IDisposable)val)?.Dispose();
		}
		for (int num = 6; num >= 1; num--)
		{
			int num2 = 380 + num * 90;
			int height = 220 + num * 60;
			Rectangle rectangle = new Rectangle(this.Width / 2 - num2 / 2, -160 + num * 8, num2, height);
			SolidBrush val2 = new SolidBrush(Color.FromArgb(5, Theme.Accent1));
			try
			{
				graphics.FillEllipse((Brush)(object)val2, rectangle);
			}
			finally
			{
				((IDisposable)val2)?.Dispose();
			}
		}
		foreach (Snow item in snow)
		{
			SolidBrush val3 = new SolidBrush(Color.FromArgb(item.Alpha, 255, 255, 255));
			try
			{
				graphics.FillEllipse((Brush)(object)val3, item.X, item.Y, item.R * 2f, item.R * 2f);
			}
			finally
			{
				((IDisposable)val3)?.Dispose();
			}
		}
		for (int num3 = 12; num3 >= 1; num3--)
		{
			RectangleF r = new RectangleF(cardRect.X - num3, cardRect.Y - num3 + 5, cardRect.Width + num3 * 2, cardRect.Height + num3 * 2);
			SolidBrush val4 = new SolidBrush(Color.FromArgb(3, 0, 0, 0));
			try
			{
				Draw.FillRound(graphics, (Brush)(object)val4, r, 18 + num3);
			}
			finally
			{
				((IDisposable)val4)?.Dispose();
			}
		}
		SolidBrush val5 = new SolidBrush(Theme.Card);
		try
		{
			Draw.FillRound(graphics, (Brush)(object)val5, cardRect, 18f);
		}
		finally
		{
			((IDisposable)val5)?.Dispose();
		}
		Pen val6 = new Pen(Theme.CardBorder, 1f);
		try
		{
			Draw.StrokeRound(graphics, val6, cardRect, 18f);
		}
		finally
		{
			((IDisposable)val6)?.Dispose();
		}
		RectangleF rectangleF = new RectangleF((float)cardRect.X + (float)(cardRect.Width - 72) / 2f, cardRect.Y + 20, 72f, 72f);
		GraphicsPath val7 = Draw.Round(rectangleF, 19f);
		try
		{
			LinearGradientBrush val8 = new LinearGradientBrush(rectangleF, Theme.Accent1, Theme.Accent2, 45f);
			try
			{
				graphics.FillPath((Brush)(object)val8, val7);
				Pen val9 = new Pen(Color.FromArgb(70, 255, 255, 255), 1f);
				try
				{
					graphics.DrawPath(val9, val7);
				}
				finally
				{
					((IDisposable)val9)?.Dispose();
				}
			}
			finally
			{
				((IDisposable)val8)?.Dispose();
			}
		}
		finally
		{
			((IDisposable)val7)?.Dispose();
		}
		SolidBrush val10 = new SolidBrush(Color.White);
		try
		{
			Draw.CenterText(graphics, "N", fLogo, (Brush)(object)val10, rectangleF);
		}
		finally
		{
			((IDisposable)val10)?.Dispose();
		}
		SolidBrush val11 = new SolidBrush(Theme.Text);
		try
		{
			Draw.CenterText(graphics, "NonClient", fTitle, (Brush)(object)val11, new RectangleF(cardRect.X, cardRect.Y + 94, cardRect.Width, 40f));
		}
		finally
		{
			((IDisposable)val11)?.Dispose();
		}
		SolidBrush val12 = new SolidBrush(Theme.Muted);
		try
		{
			Draw.CenterText(graphics, "KLIENT PVP  •  NON-PREMIUM", fSub, (Brush)(object)val12, new RectangleF(cardRect.X, cardRect.Y + 132, cardRect.Width, 18f));
		}
		finally
		{
			((IDisposable)val12)?.Dispose();
		}
		SolidBrush val13 = new SolidBrush(Theme.Muted);
		try
		{
			graphics.DrawString("WERSJA MINECRAFT", fLabel, (Brush)(object)val13, new RectangleF(cardRect.X + 40, cardRect.Y + 162, 360f, 16f));
		}
		finally
		{
			((IDisposable)val13)?.Dispose();
		}
		SolidBrush val14 = new SolidBrush(((Control)versionBox).Enabled ? Theme.Input : Color.FromArgb(13, 18, 30));
		try
		{
			Draw.FillRound(graphics, (Brush)(object)val14, new RectangleF(cardRect.X + 39, cardRect.Y + 179, 362f, 32f), 8f);
		}
		finally
		{
			((IDisposable)val14)?.Dispose();
		}
		Pen val15 = new Pen(((Control)versionBox).Focused ? Theme.Accent1 : Theme.CardBorder, 1f);
		try
		{
			Draw.StrokeRound(graphics, val15, new RectangleF(cardRect.X + 39, cardRect.Y + 179, 362f, 32f), 8f);
		}
		finally
		{
			((IDisposable)val15)?.Dispose();
		}
		SolidBrush val16 = new SolidBrush(versionNoteColor);
		try
		{
			Draw.CenterText(graphics, versionNote, fSmall, (Brush)(object)val16, new RectangleF(cardRect.X + 16, cardRect.Y + 214, cardRect.Width - 32, 18f));
		}
		finally
		{
			((IDisposable)val16)?.Dispose();
		}
		SolidBrush val17 = new SolidBrush(Theme.Muted);
		try
		{
			graphics.DrawString("NICKNAME", fLabel, (Brush)(object)val17, new RectangleF(inputRect.X, inputRect.Y - 18, inputRect.Width, 16f));
		}
		finally
		{
			((IDisposable)val17)?.Dispose();
		}
		SolidBrush val18 = new SolidBrush(Theme.Input);
		try
		{
			Draw.FillRound(graphics, (Brush)(object)val18, inputRect, 10f);
		}
		finally
		{
			((IDisposable)val18)?.Dispose();
		}
		Pen val19 = new Pen(((Control)nickBox).Focused ? Theme.Accent1 : Theme.CardBorder, 1f);
		try
		{
			Draw.StrokeRound(graphics, val19, inputRect, 10f);
		}
		finally
		{
			((IDisposable)val19)?.Dispose();
		}
		SolidBrush val20 = new SolidBrush(statusColor);
		try
		{
			Draw.CenterText(graphics, status, fStatus, (Brush)(object)val20, new RectangleF(cardRect.X + 20, cardRect.Y + 416, cardRect.Width - 40, 24f));
		}
		finally
		{
			((IDisposable)val20)?.Dispose();
		}
		SolidBrush val21 = new SolidBrush(Theme.Muted);
		try
		{
			graphics.DrawString("Minecraft " + cfg.Version + "  •  " + ShortMode(), fSmall, (Brush)(object)val21, new RectangleF(24f, this.Height - 32, 520f, 20f));
			StringFormat val22 = new StringFormat();
			try
			{
				val22.Alignment = (StringAlignment)2;
				graphics.DrawString("NonClient v1.0", fSmall, (Brush)(object)val21, new RectangleF(this.Width - 424, this.Height - 32, 400f, 20f), val22);
			}
			finally
			{
				((IDisposable)val22)?.Dispose();
			}
		}
		finally
		{
			((IDisposable)val21)?.Dispose();
		}
		Rectangle rectangle2 = new Rectangle(24, 14, 26, 26);
		GraphicsPath val23 = Draw.Round(rectangle2, 7f);
		try
		{
			LinearGradientBrush val24 = new LinearGradientBrush(rectangle2, Theme.Accent1, Theme.Accent2, 45f);
			try
			{
				graphics.FillPath((Brush)(object)val24, val23);
			}
			finally
			{
				((IDisposable)val24)?.Dispose();
			}
		}
		finally
		{
			((IDisposable)val23)?.Dispose();
		}
		SolidBrush val25 = new SolidBrush(Color.White);
		try
		{
			Draw.CenterText(graphics, "N", fMini, (Brush)(object)val25, rectangle2);
		}
		finally
		{
			((IDisposable)val25)?.Dispose();
		}
		SolidBrush val26 = new SolidBrush(Theme.Text);
		try
		{
			graphics.DrawString("NonClient", fBrand, (Brush)(object)val26, 58f, 16f);
		}
		finally
		{
			((IDisposable)val26)?.Dispose();
		}
		SolidBrush val27 = new SolidBrush(Theme.Muted);
		try
		{
			graphics.DrawString("v1.0", fSmall, (Brush)(object)val27, 142f, 20f);
		}
		finally
		{
			((IDisposable)val27)?.Dispose();
		}
		DrawTopButton(graphics, minRect, "−", hoverTop == 1);
		DrawTopButton(graphics, closeRect, "×", hoverTop == 2);
		Pen val28 = new Pen(Color.FromArgb(30, 41, 59), 1f);
		try
		{
			graphics.DrawRectangle(val28, 0, 0, this.Width - 1, this.Height - 1);
		}
		finally
		{
			((IDisposable)val28)?.Dispose();
		}
	}

	private void DrawTopButton(Graphics g, Rectangle r, string glyph, bool hover)
	{
		//IL_000f: Unknown result type (might be due to invalid IL or missing references)
		//IL_0015: Expected O, but got Unknown
		//IL_0043: Unknown result type (might be due to invalid IL or missing references)
		//IL_0049: Expected O, but got Unknown
		if (hover)
		{
			SolidBrush val = new SolidBrush(Color.FromArgb(26, 36, 56));
			try
			{
				Draw.FillRound(g, (Brush)(object)val, r, 8f);
			}
			finally
			{
				((IDisposable)val)?.Dispose();
			}
		}
		SolidBrush val2 = new SolidBrush(hover ? Theme.Text : Theme.Muted);
		try
		{
			Draw.CenterText(g, glyph, fTop, (Brush)(object)val2, r);
		}
		finally
		{
			((IDisposable)val2)?.Dispose();
		}
	}

	protected override void OnMouseMove(MouseEventArgs e)
	{
		base.OnMouseMove(e);
		int num = 0;
		if (closeRect.Contains(e.Location))
		{
			num = 2;
		}
		else if (minRect.Contains(e.Location))
		{
			num = 1;
		}
		if (num != hoverTop)
		{
			hoverTop = num;
			this.Cursor = ((num != 0) ? Cursors.Hand : Cursors.Default);
			this.Invalidate();
		}
	}

	protected override void OnMouseLeave(EventArgs e)
	{
		base.OnMouseLeave(e);
		if (hoverTop != 0)
		{
			hoverTop = 0;
			this.Cursor = Cursors.Default;
			this.Invalidate();
		}
	}

	protected override void OnMouseClick(MouseEventArgs e)
	{
		base.OnMouseClick(e);
		if (closeRect.Contains(e.Location))
		{
			this.Close();
		}
		else if (minRect.Contains(e.Location))
		{
			this.WindowState = (FormWindowState)1;
		}
	}

	protected override void OnMouseDown(MouseEventArgs e)
	{
		//IL_0008: Unknown result type (might be due to invalid IL or missing references)
		//IL_0012: Invalid comparison between Unknown and I4
		base.OnMouseDown(e);
		if ((int)e.Button == 1048576 && e.Y < 56 && !minRect.Contains(e.Location) && !closeRect.Contains(e.Location))
		{
			ReleaseCapture();
			SendMessage(this.Handle, 161, (IntPtr)2, IntPtr.Zero);
		}
	}

	private async void PlayClick(object sender, EventArgs e)
	{
		if (busy)
		{
			return;
		}
		string nick = ((Control)nickBox).Text.Trim();
		if (!ValidNick(nick))
		{
			MessageBox.Show((IWin32Window)(object)this, "Nick musi miec 3-16 znakow: litery, cyfry lub _", "NonClient", (MessageBoxButtons)0, (MessageBoxIcon)48);
			((Control)nickBox).Focus();
			return;
		}
		cfg.Nick = nick;
		if (versionBox.SelectedItem is VersionEntry selected)
		{
			cfg.Version = selected.Id;
		}
		cfg.Save();
		busy = true;
		progress.Value = 0;
		SetBusy(b: true);
		status = "Sprawdzanie plikow...";
		statusColor = Theme.Muted;
		this.Invalidate();
		try
		{
			int num = default(int);
			_ = num;
			_ = 0;
			try
			{
				Installer installer = new Installer(cfg);
				Progress<ProgressInfo> p = new Progress<ProgressInfo>(delegate(ProgressInfo info)
				{
					status = info.Text;
					statusColor = Theme.Muted;
					progress.Value = info.Percent;
					this.Invalidate();
				});
				LaunchPlan plan = await installer.PrepareAsync(p);
				status = "Uruchamianie Minecraft...";
				progress.Value = 100;
				this.Invalidate();
				StartGame(plan);
			}
			catch (Exception ex)
			{
				Log.Write("Blad uruchamiania: " + ex);
				string text = ex.Message;
				if (text != null && text.Length > 180)
				{
					text = text.Substring(0, 180) + "...";
				}
				status = "Blad: " + text;
				statusColor = Theme.Red;
				this.Invalidate();
				MessageBox.Show((IWin32Window)(object)this, ex.Message, "NonClient - blad", (MessageBoxButtons)0, (MessageBoxIcon)16);
			}
		}
		finally
		{
			busy = false;
			SetBusy(b: false);
		}
	}

	private void StartGame(LaunchPlan plan)
	{
		Log.Write("Start gry: " + plan.Java + " | " + plan.WorkingDir);
		Log.Write("Argumenty gry: " + plan.Arguments);
		ProcessStartInfo processStartInfo = new ProcessStartInfo(plan.Java, plan.Arguments);
		processStartInfo.WorkingDirectory = plan.WorkingDir;
		processStartInfo.UseShellExecute = false;
		processStartInfo.CreateNoWindow = true;
		if (cfg.ShowConsole)
		{
			string text = Path.Combine(Path.GetDirectoryName(plan.Java), "java.exe");
			if (File.Exists(text))
			{
				processStartInfo.FileName = text;
			}
			processStartInfo.CreateNoWindow = false;
		}
		else
		{
			processStartInfo.RedirectStandardOutput = true;
			processStartInfo.RedirectStandardError = true;
			processStartInfo.StandardOutputEncoding = Encoding.UTF8;
			processStartInfo.StandardErrorEncoding = Encoding.UTF8;
		}
		try
		{
			processStartInfo.EnvironmentVariables.Remove("JAVA_TOOL_OPTIONS");
		}
		catch
		{
		}
		try
		{
			processStartInfo.EnvironmentVariables.Remove("_JAVA_OPTIONS");
		}
		catch
		{
		}
		game = new Process();
		game.StartInfo = processStartInfo;
		game.EnableRaisingEvents = true;
		game.Exited += GameExited;
		if (processStartInfo.RedirectStandardOutput)
		{
			game.OutputDataReceived += delegate(object s, DataReceivedEventArgs a)
			{
				if (a.Data != null)
				{
					Log.Write("[gra] " + a.Data);
				}
			};
			game.ErrorDataReceived += delegate(object s, DataReceivedEventArgs a)
			{
				if (a.Data != null)
				{
					Log.Write("[gra-err] " + a.Data);
				}
			};
		}
		game.Start();
		Log.Write("Proces gry uruchomiony, pid=" + game.Id);
		if (processStartInfo.RedirectStandardOutput)
		{
			game.BeginOutputReadLine();
			game.BeginErrorReadLine();
		}
		status = "Gra uruchomiona. Milej gry!";
		statusColor = Theme.Green;
		this.Invalidate();
	}

	private void GameExited(object sender, EventArgs e)
	{
		Log.Write("Gra zakonczona (zdarzenie Exited)");
		try
		{
			this.BeginInvoke((Delegate)(Action)delegate
			{
				game = null;
				status = "Gra zamknieta";
				statusColor = Theme.Muted;
				SetBusy(b: false);
				this.Invalidate();
				Log.Write("Launcher gotowy po zamknieciu gry");
			});
		}
		catch (Exception ex)
		{
			Log.Write("GameExited: " + ex.Message);
		}
	}

	protected override void OnFormClosing(FormClosingEventArgs e)
	{
		//IL_0006: Unknown result type (might be due to invalid IL or missing references)
		Log.Write(string.Concat("Zamykanie launchera (powod=", e.CloseReason, ")"));
		base.OnFormClosing(e);
	}

	private void SetBusy(bool b)
	{
		bool flag = game != null && !game.HasExited;
		((Control)playBtn).Enabled = !b && !flag;
		((Control)playBtn).Text = (b ? "PRZYGOTOWANIE..." : (flag ? "W GRZE" : "GRAJ"));
		((Control)nickBox).Enabled = !b && !flag;
		((Control)versionBox).Enabled = !b && !flag;
		((Control)settingsBtn).Enabled = !b && !flag;
		((Control)progress).Visible = b;
		if (!b)
		{
			((Control)progress).Visible = false;
		}
		if (versionBox != null)
		{
			((Control)versionBox).Invalidate();
		}
	}

	private static bool ValidNick(string s)
	{
		if (s == null || s.Length < 3 || s.Length > 16)
		{
			return false;
		}
		foreach (char c in s)
		{
			if (c != '_' && (c >= '\u0080' || !char.IsLetterOrDigit(c)))
			{
				return false;
			}
		}
		return true;
	}

	private void SettingsClick(object sender, EventArgs e)
	{
		//IL_000e: Unknown result type (might be due to invalid IL or missing references)
		//IL_0014: Invalid comparison between Unknown and I4
		SettingsForm settingsForm = new SettingsForm(cfg);
		try
		{
			if ((int)((Form)settingsForm).ShowDialog((IWin32Window)(object)this) == 1)
			{
				cfg.Save();
				this.Invalidate();
			}
		}
		finally
		{
			((IDisposable)settingsForm)?.Dispose();
		}
	}

	private void OpenVersionPicker()
	{
		try
		{
			versionBox.DroppedDown = false;
		}
		catch
		{
		}
		if (versions == null || versions.Count == 0)
		{
			return;
		}
		using VersionForm versionForm = new VersionForm(versions, cfg.Version);
		if (versionForm.ShowDialog(this) == DialogResult.OK && versionForm.Selected != null)
		{
			for (int i = 0; i < versionBox.Items.Count; i++)
			{
				if (versionBox.Items[i] is VersionEntry versionEntry && versionEntry.Id == versionForm.Selected.Id)
				{
					versionBox.SelectedIndex = i;
					break;
				}
			}
		}
		this.Invalidate();
	}

	private void ModsClick(object sender, EventArgs e)
	{
		VersionEntry versionEntry = ((versionBox != null) ? (versionBox.SelectedItem as VersionEntry) : null);
		string text = ((versionEntry != null) ? versionEntry.Id : cfg.Version);
		bool fabric = versionEntry == null || Installer.IsFabricCandidate(versionEntry);
		using ModsForm modsForm = new ModsForm(text, fabric);
		modsForm.ShowDialog(this);
		this.Invalidate();
	}

	private void FolderClick(object sender, EventArgs e)
	{
		//IL_002d: Unknown result type (might be due to invalid IL or missing references)
		try
		{
			Directory.CreateDirectory(Paths.McDir);
			Process.Start("explorer.exe", Paths.McDir);
		}
		catch (Exception ex)
		{
			MessageBox.Show((IWin32Window)(object)this, ex.Message, "NonClient", (MessageBoxButtons)0, (MessageBoxIcon)16);
		}
	}

	private void MakeSnow()
	{
		this.snow.Clear();
		for (int i = 0; i < 90; i++)
		{
			Snow snow = new Snow();
			snow.X = (float)rnd.NextDouble() * (float)this.Width;
			snow.Y = (float)rnd.NextDouble() * (float)this.Height;
			snow.R = (float)(1.0 + rnd.NextDouble() * 2.2);
			snow.Speed = (float)(0.2 + rnd.NextDouble() * 0.9);
			snow.Alpha = 30 + rnd.Next(90);
			this.snow.Add(snow);
		}
	}

	private void SnowTick(object sender, EventArgs e)
	{
		foreach (Snow item in snow)
		{
			item.Y += item.Speed;
			if (item.Y > (float)(this.Height + 4))
			{
				item.Y = -4f;
				item.X = rnd.Next(this.Width);
			}
		}
		this.Invalidate();
	}

	protected override void Dispose(bool disposing)
	{
		if (disposing)
		{
			if (snowTimer != null)
			{
				((Component)(object)snowTimer).Dispose();
			}
			if (fTitle != null)
			{
				fTitle.Dispose();
			}
			if (fSub != null)
			{
				fSub.Dispose();
			}
			if (fLabel != null)
			{
				fLabel.Dispose();
			}
			if (fStatus != null)
			{
				fStatus.Dispose();
			}
			if (fSmall != null)
			{
				fSmall.Dispose();
			}
			if (fBrand != null)
			{
				fBrand.Dispose();
			}
			if (fLogo != null)
			{
				fLogo.Dispose();
			}
			if (fTop != null)
			{
				fTop.Dispose();
			}
			if (fMini != null)
			{
				fMini.Dispose();
			}
		}
		base.Dispose(disposing);
	}
}
