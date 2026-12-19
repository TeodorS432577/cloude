using System;
using System.Collections.Generic;
using System.Drawing;
using System.Drawing.Drawing2D;
using System.Runtime.InteropServices;
using System.Windows.Forms;

namespace NonClient;

/// <summary>Wybor wersji w stylu Lunar: po lewej glowne wersje (1.21, 1.20...), po prawej kafelki podwersji.</summary>
internal class VersionForm : Form
{
	private readonly List<string> majors = new List<string>();

	private readonly Dictionary<string, List<VersionEntry>> groups = new Dictionary<string, List<VersionEntry>>();

	private readonly Font fTitle = new Font("Segoe UI Semibold", 16f);

	private readonly Font fSub = new Font("Segoe UI", 9f);

	private readonly Font fMajor = new Font("Segoe UI Semibold", 10.5f);

	private readonly Font fTile = new Font("Segoe UI Semibold", 13f);

	private readonly Font fBadge = new Font("Segoe UI Semibold", 7.5f);

	private string major;

	private Point mouse = new Point(-1, -1);

	private Rectangle closeRect;

	private int majorScroll;

	public VersionEntry Selected { get; private set; }

	[DllImport("user32.dll")]
	private static extern bool ReleaseCapture();

	[DllImport("user32.dll")]
	private static extern IntPtr SendMessage(IntPtr hWnd, int msg, IntPtr wParam, IntPtr lParam);

	public VersionForm(List<VersionEntry> versions, string current)
	{
		Text = "NonClient - wersje";
		FormBorderStyle = FormBorderStyle.None;
		StartPosition = FormStartPosition.CenterParent;
		ClientSize = new Size(720, 480);
		DoubleBuffered = true;
		BackColor = Theme.Bg2;
		AutoScaleMode = AutoScaleMode.None;
		KeyPreview = true;
		closeRect = new Rectangle(ClientSize.Width - 46, 16, 32, 28);
		foreach (VersionEntry v in versions)
		{
			string key = MajorOf(v.Id);
			if (!groups.TryGetValue(key, out var list))
			{
				list = new List<VersionEntry>();
				groups[key] = list;
				majors.Add(key);
			}
			list.Add(v);
			if (v.Id == current)
			{
				major = key;
			}
		}
		if (major == null && majors.Count > 0)
		{
			major = majors[0];
		}
		Selected = null;
		this.current = current;
	}

	private readonly string current;

	/// <summary>"1.21.4" -> "1.21", "26.1.2" -> "26.1", "1.8.9" -> "1.8".</summary>
	public static string MajorOf(string id)
	{
		if (string.IsNullOrEmpty(id))
		{
			return "?";
		}
		string[] p = id.Split('.');
		return p.Length >= 2 ? p[0] + "." + p[1] : id;
	}

	private static int Kind(VersionEntry v)
	{
		if (Installer.HasHud(v.Id))
		{
			return 2;
		}
		return Installer.IsFabricCandidate(v) ? 1 : 0;
	}

	private Rectangle MajorRect(int i)
	{
		return new Rectangle(20, 84 + i * 38 - majorScroll, 150, 32);
	}

	private Rectangle TileRect(int i)
	{
		int cols = 3;
		int w = (ClientSize.Width - 200 - 20 - (cols - 1) * 12) / cols;
		return new Rectangle(196 + i % cols * (w + 12), 84 + i / cols * 84, w, 72);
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
			g.DrawString("WERSJE", fTitle, t, 18f, 12f);
			g.DrawString("Wybierz wersję Minecraft • HUD = mod NonClient, Fabric = możesz dodać mody", fSub, m, 21f, 42f);
		}
		if (closeRect.Contains(mouse))
		{
			using SolidBrush hb = new SolidBrush(Color.FromArgb(200, 60, 60));
			Draw.FillRound(g, hb, closeRect, 6f);
		}
		using (SolidBrush xb = new SolidBrush(Theme.Text))
		{
			Draw.CenterText(g, "✕", fSub, xb, closeRect);
		}
		g.SetClip(new Rectangle(0, 78, 186, ClientSize.Height - 90));
		for (int i = 0; i < majors.Count; i++)
		{
			Rectangle r = MajorRect(i);
			bool on = majors[i] == major;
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
			bool hud = false;
			foreach (VersionEntry v in groups[majors[i]])
			{
				hud |= Installer.HasHud(v.Id);
			}
			using SolidBrush tb = new SolidBrush(on ? Color.White : Theme.Text);
			g.DrawString(majors[i] + (groups[majors[i]].Count > 1 ? ".x" : ""), fMajor, tb, r.X + 12, r.Y + 6);
			if (hud)
			{
				using SolidBrush hb2 = new SolidBrush(on ? Color.White : Theme.Green);
				g.DrawString("HUD", fBadge, hb2, r.Right - 36, r.Y + 9);
			}
		}
		g.ResetClip();
		if (major != null)
		{
			List<VersionEntry> list = groups[major];
			for (int i = 0; i < list.Count; i++)
			{
				VersionEntry v = list[i];
				Rectangle r = TileRect(i);
				bool hover = r.Contains(mouse);
				bool sel = v.Id == current;
				using (SolidBrush cb = new SolidBrush(hover ? Color.FromArgb(26, 36, 56) : Theme.Card))
				{
					Draw.FillRound(g, cb, r, 8f);
				}
				using (Pen p = new Pen(sel ? Theme.Accent2 : (hover ? Theme.Accent1 : Theme.CardBorder), sel ? 2f : 1f))
				{
					Draw.StrokeRound(g, p, r, 8f);
				}
				using (SolidBrush tb = new SolidBrush(Theme.Text))
				{
					g.DrawString(v.Id, fTile, tb, r.X + 12, r.Y + 10);
				}
				int kind = Kind(v);
				string badge = kind == 2 ? "FABRIC + HUD" : (kind == 1 ? "FABRIC" : "VANILLA");
				Color bc = kind == 2 ? Theme.Green : (kind == 1 ? Theme.Accent2 : Theme.Muted);
				SizeF bs = g.MeasureString(badge, fBadge);
				RectangleF br = new RectangleF(r.X + 12, r.Bottom - 26, bs.Width + 12, 18);
				using (SolidBrush bb = new SolidBrush(Color.FromArgb(40, bc)))
				{
					Draw.FillRound(g, bb, br, 9f);
				}
				using (SolidBrush bt = new SolidBrush(bc))
				{
					Draw.CenterText(g, badge, fBadge, bt, br);
				}
				if (sel)
				{
					using SolidBrush st = new SolidBrush(Theme.Accent2);
					g.DrawString("✓", fTile, st, r.Right - 30, r.Y + 10);
				}
			}
		}
	}

	protected override void OnMouseMove(MouseEventArgs e)
	{
		base.OnMouseMove(e);
		mouse = e.Location;
		Invalidate();
	}

	protected override void OnMouseWheel(MouseEventArgs e)
	{
		base.OnMouseWheel(e);
		if (e.X < 186)
		{
			int max = Math.Max(0, majors.Count * 38 - (ClientSize.Height - 96));
			majorScroll = Math.Max(0, Math.Min(max, majorScroll - e.Delta / 120 * 38));
			Invalidate();
		}
	}

	protected override void OnMouseDown(MouseEventArgs e)
	{
		base.OnMouseDown(e);
		if (e.Button == MouseButtons.Left && e.Y < 70 && !closeRect.Contains(e.Location))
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
		if (e.X < 186)
		{
			for (int i = 0; i < majors.Count; i++)
			{
				if (MajorRect(i).Contains(e.Location))
				{
					major = majors[i];
					Invalidate();
					return;
				}
			}
			return;
		}
		if (major == null)
		{
			return;
		}
		List<VersionEntry> list = groups[major];
		for (int i = 0; i < list.Count; i++)
		{
			if (TileRect(i).Contains(e.Location))
			{
				Selected = list[i];
				DialogResult = DialogResult.OK;
				Close();
				return;
			}
		}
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
}
