using System;
using System.Drawing;
using System.Drawing.Drawing2D;
using System.Windows.Forms;

namespace NonClient;

internal class NCProgress : Control
{
	private int value;

	public int Value
	{
		get
		{
			return value;
		}
		set
		{
			this.value = Math.Max(0, Math.Min(100, value));
			this.Invalidate();
		}
	}

	public NCProgress()
	{
		this.SetStyle((ControlStyles)141314, true);
		this.BackColor = Theme.Card;
		this.Height = 6;
	}

	protected override void OnPaint(PaintEventArgs e)
	{
		//IL_0038: Unknown result type (might be due to invalid IL or missing references)
		//IL_003e: Expected O, but got Unknown
		//IL_00c7: Unknown result type (might be due to invalid IL or missing references)
		//IL_00ce: Expected O, but got Unknown
		Graphics graphics = e.Graphics;
		graphics.SmoothingMode = (SmoothingMode)4;
		RectangleF r = new RectangleF(0f, 0f, this.Width, this.Height);
		SolidBrush val = new SolidBrush(Color.FromArgb(30, 41, 59));
		try
		{
			Draw.FillRound(graphics, (Brush)(object)val, r, (float)this.Height / 2f);
		}
		finally
		{
			((IDisposable)val)?.Dispose();
		}
		float num = (float)(this.Width * value) / 100f;
		if (num > 2f)
		{
			RectangleF r2 = new RectangleF(0f, 0f, num, this.Height);
			LinearGradientBrush val2 = new LinearGradientBrush(new RectangleF(0f, 0f, Math.Max(2, this.Width), this.Height), Theme.Accent1, Theme.Accent2, 0f);
			try
			{
				Draw.FillRound(graphics, (Brush)(object)val2, r2, (float)this.Height / 2f);
			}
			finally
			{
				((IDisposable)val2)?.Dispose();
			}
		}
	}
}
