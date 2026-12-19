using System;
using System.Drawing;
using System.Drawing.Drawing2D;

namespace NonClient;

internal static class Draw
{
	public static GraphicsPath Round(RectangleF r, float radius)
	{
		//IL_0000: Unknown result type (might be due to invalid IL or missing references)
		//IL_0006: Expected O, but got Unknown
		GraphicsPath val = new GraphicsPath();
		float num = Math.Min(radius * 2f, Math.Min(r.Width, r.Height));
		if (num <= 1f)
		{
			val.AddRectangle(r);
			return val;
		}
		val.AddArc(r.X, r.Y, num, num, 180f, 90f);
		val.AddArc(r.Right - num, r.Y, num, num, 270f, 90f);
		val.AddArc(r.Right - num, r.Bottom - num, num, num, 0f, 90f);
		val.AddArc(r.X, r.Bottom - num, num, num, 90f, 90f);
		val.CloseFigure();
		return val;
	}

	public static void FillRound(Graphics g, Brush b, RectangleF r, float radius)
	{
		GraphicsPath val = Round(r, radius);
		try
		{
			g.FillPath(b, val);
		}
		finally
		{
			((IDisposable)val)?.Dispose();
		}
	}

	public static void StrokeRound(Graphics g, Pen pen, RectangleF r, float radius)
	{
		GraphicsPath val = Round(r, radius);
		try
		{
			g.DrawPath(pen, val);
		}
		finally
		{
			((IDisposable)val)?.Dispose();
		}
	}

	public static void CenterText(Graphics g, string text, Font font, Brush brush, RectangleF rect)
	{
		//IL_0000: Unknown result type (might be due to invalid IL or missing references)
		//IL_0006: Expected O, but got Unknown
		StringFormat val = new StringFormat();
		try
		{
			val.Alignment = (StringAlignment)1;
			val.LineAlignment = (StringAlignment)1;
			g.DrawString(text, font, brush, rect, val);
		}
		finally
		{
			((IDisposable)val)?.Dispose();
		}
	}

	public static Color Lighten(Color c, int amount)
	{
		return Color.FromArgb(c.A, Math.Min(255, c.R + amount), Math.Min(255, c.G + amount), Math.Min(255, c.B + amount));
	}
}
