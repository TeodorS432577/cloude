namespace NonClient;

internal class ProgressInfo
{
	public string Text;

	public int Percent;

	public ProgressInfo(string text, int percent)
	{
		Text = text;
		Percent = percent;
	}
}
