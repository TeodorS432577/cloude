using System;
using System.Drawing;
using System.Drawing.Drawing2D;
using System.Drawing.Text;
using System.Windows.Forms;

namespace NonClient;

internal class NCButton : Control
{
	public bool Accent;

	private bool hover;

	private bool down;

	public NCButton()
	{
		//IL_0033: Unknown result type (might be due to invalid IL or missing references)
		//IL_003d: Expected O, but got Unknown
		this.SetStyle((ControlStyles)141314, true);
		this.BackColor = Theme.Card;
		this.ForeColor = Theme.Text;
		this.Font = new Font("Segoe UI Semibold", 10f);
		this.Cursor = Cursors.Hand;
		this.TabStop = false;
	}

	protected override void OnMouseEnter(EventArgs e)
	{
		hover = true;
		this.Invalidate();
		base.OnMouseEnter(e);
	}

	protected override void OnMouseLeave(EventArgs e)
	{
		hover = false;
		down = false;
		this.Invalidate();
		base.OnMouseLeave(e);
	}

	protected override void OnMouseDown(MouseEventArgs e)
	{
		down = true;
		this.Invalidate();
		base.OnMouseDown(e);
	}

	protected override void OnMouseUp(MouseEventArgs e)
	{
		down = false;
		this.Invalidate();
		base.OnMouseUp(e);
	}

	protected override void OnEnabledChanged(EventArgs e)
	{
		this.Invalidate();
		base.OnEnabledChanged(e);
	}

	protected override void OnPaint(PaintEventArgs e)
	{
		//IL_0107: Unknown result type (might be due to invalid IL or missing references)
		//IL_010e: Expected O, but got Unknown
		//IL_0093: Unknown result type (might be due to invalid IL or missing references)
		//IL_009a: Expected O, but got Unknown
		//IL_013f: Unknown result type (might be due to invalid IL or missing references)
		//IL_0146: Expected O, but got Unknown
		//IL_00c7: Unknown result type (might be due to invalid IL or missing references)
		//IL_00ce: Expected O, but got Unknown
		//IL_0175: Unknown result type (might be due to invalid IL or missing references)
		//IL_017c: Expected O, but got Unknown
		//IL_01ad: Unknown result type (might be due to invalid IL or missing references)
		//IL_01b4: Expected O, but got Unknown
		Graphics graphics = e.Graphics;
		graphics.SmoothingMode = (SmoothingMode)4;
		graphics.TextRenderingHint = (TextRenderingHint)3;
		RectangleF rectangleF = new RectangleF(0.5f, 0.5f, (float)this.Width - 1f, (float)this.Height - 1f);
		float radius = 10f;
		if (Accent)
		{
			Color color = (hover ? Draw.Lighten(Theme.Accent1, 18) : Theme.Accent1);
			Color color2 = (hover ? Draw.Lighten(Theme.Accent2, 18) : Theme.Accent2);
			LinearGradientBrush val = new LinearGradientBrush(rectangleF, color, color2, 45f);
			try
			{
				Draw.FillRound(graphics, (Brush)(object)val, rectangleF, radius);
			}
			finally
			{
				((IDisposable)val)?.Dispose();
			}
			if (down)
			{
				SolidBrush val2 = new SolidBrush(Color.FromArgb(45, 0, 0, 0));
				try
				{
					Draw.FillRound(graphics, (Brush)(object)val2, rectangleF, radius);
				}
				finally
				{
					((IDisposable)val2)?.Dispose();
				}
			}
		}
		else
		{
			Color color3 = (hover ? Color.FromArgb(26, 36, 56) : Theme.Card);
			SolidBrush val3 = new SolidBrush(color3);
			try
			{
				Draw.FillRound(graphics, (Brush)(object)val3, rectangleF, radius);
			}
			finally
			{
				((IDisposable)val3)?.Dispose();
			}
			Pen val4 = new Pen(hover ? Theme.Accent1 : Theme.CardBorder, 1f);
			try
			{
				Draw.StrokeRound(graphics, val4, rectangleF, radius);
			}
			finally
			{
				((IDisposable)val4)?.Dispose();
			}
		}
		if (!this.Enabled)
		{
			SolidBrush val5 = new SolidBrush(Color.FromArgb(140, Theme.Bg1));
			try
			{
				Draw.FillRound(graphics, (Brush)(object)val5, rectangleF, radius);
			}
			finally
			{
				((IDisposable)val5)?.Dispose();
			}
		}
		Color color4 = (this.Enabled ? this.ForeColor : Theme.Muted);
		SolidBrush val6 = new SolidBrush(color4);
		try
		{
			Draw.CenterText(graphics, this.Text, this.Font, (Brush)(object)val6, rectangleF);
		}
		finally
		{
			((IDisposable)val6)?.Dispose();
		}
	}
}
