namespace NonClient;

internal class VersionEntry
{
	public string Id;

	public string Type;

	public string ReleaseTime;

	public string Url;

	public override string ToString()
	{
		string text = (string.IsNullOrEmpty(Type) ? "release" : Type);
		if (!(text == "release"))
		{
			_ = " [" + text + "]";
		}
		if (Installer.HasHud(Id))
		{
			if (Id == "1.21.11")
			{
				return Id + "  •  Fabric + HUD NonClient";
			}
			return Id + "  •  Fabric + HUD";
		}
		if (Installer.IsFabricCandidate(this))
		{
			return Id + "  •  Fabric (bez HUD)";
		}
		return Id + "  •  Vanilla";
	}
}
