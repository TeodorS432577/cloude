using System.Diagnostics;
using System.Drawing;
using System.IO;
using System.Windows.Forms;

namespace NonClient;

internal class SettingsForm : Form
{
	private Config cfg;

	private ComboBox ram;

	private CheckBox console;

	private Label javaLabel;

	public SettingsForm(Config c)
	{
		//IL_0070: Unknown result type (might be due to invalid IL or missing references)
		//IL_007a: Expected O, but got Unknown
		//IL_0081: Unknown result type (might be due to invalid IL or missing references)
		//IL_0087: Expected O, but got Unknown
		//IL_00c0: Unknown result type (might be due to invalid IL or missing references)
		//IL_00ca: Expected O, but got Unknown
		//IL_01d4: Unknown result type (might be due to invalid IL or missing references)
		//IL_01de: Expected O, but got Unknown
		//IL_024c: Unknown result type (might be due to invalid IL or missing references)
		//IL_0253: Expected O, but got Unknown
		//IL_0293: Unknown result type (might be due to invalid IL or missing references)
		//IL_029d: Expected O, but got Unknown
		//IL_0330: Unknown result type (might be due to invalid IL or missing references)
		//IL_033a: Expected O, but got Unknown
		//IL_03ac: Unknown result type (might be due to invalid IL or missing references)
		//IL_03b6: Expected O, but got Unknown
		//IL_041a: Unknown result type (might be due to invalid IL or missing references)
		//IL_0424: Expected O, but got Unknown
		cfg = c;
		this.Text = "NonClient - ustawienia";
		this.FormBorderStyle = (FormBorderStyle)3;
		this.StartPosition = (FormStartPosition)4;
		this.MaximizeBox = false;
		this.MinimizeBox = false;
		this.ClientSize = new Size(520, 348);
		this.BackColor = Theme.Card;
		this.ForeColor = Theme.Text;
		this.Font = new Font("Segoe UI", 9.5f);
		this.AutoScaleMode = (AutoScaleMode)0;
		Label val = new Label();
		((Control)val).Text = "Pamiec RAM";
		((Control)val).ForeColor = Theme.Muted;
		((Control)val).Bounds = new Rectangle(24, 20, 200, 20);
		this.Controls.Add((Control)(object)val);
		ram = new ComboBox();
		ram.DropDownStyle = (ComboBoxStyle)2;
		ram.FlatStyle = (FlatStyle)0;
		((Control)ram).BackColor = Theme.Input;
		((Control)ram).ForeColor = Theme.Text;
		((Control)ram).Bounds = new Rectangle(24, 44, 200, 26);
		string[] array = new string[7] { "2 GB", "3 GB", "4 GB", "6 GB", "8 GB", "12 GB", "16 GB" };
		int[] array2 = new int[7] { 2048, 3072, 4096, 6144, 8192, 12288, 16384 };
		int selectedIndex = 2;
		for (int i = 0; i < array.Length; i++)
		{
			ram.Items.Add((object)array[i]);
			if (array2[i] == cfg.RamMb)
			{
				selectedIndex = i;
			}
		}
		((ListControl)ram).SelectedIndex = selectedIndex;
		this.Controls.Add((Control)(object)ram);
		console = new CheckBox();
		((Control)console).Text = "Pokaz konsole gry (debug)";
		((Control)console).ForeColor = Theme.Text;
		((ButtonBase)console).FlatStyle = (FlatStyle)0;
		((Control)console).Bounds = new Rectangle(24, 88, 300, 24);
		console.Checked = cfg.ShowConsole;
		this.Controls.Add((Control)(object)console);
		Label val2 = new Label();
		((Control)val2).Text = "Java (wykryta / pobierana automatycznie)";
		((Control)val2).ForeColor = Theme.Muted;
		((Control)val2).Bounds = new Rectangle(24, 128, 420, 20);
		this.Controls.Add((Control)(object)val2);
		javaLabel = new Label();
		javaLabel.AutoEllipsis = true;
		((Control)javaLabel).ForeColor = Theme.Text;
		((Control)javaLabel).Bounds = new Rectangle(24, 150, 472, 66);
		string text = Installer.DescribeJava();
		((Control)javaLabel).Text = ((text == null) ? "Nie znaleziono Javy - wymagana wersja (8, 17, 21 lub 25) zostanie pobrana automatycznie przy pierwszym uruchomieniu." : (text + "\r\nBrakujaca wersja Javy zostanie pobrana automatycznie."));
		this.Controls.Add((Control)(object)javaLabel);
		NCButton nCButton = new NCButton();
		((Control)nCButton).Text = "OTWORZ FOLDER";
		((Control)nCButton).Font = new Font("Segoe UI Semibold", 8.5f);
		((Control)nCButton).Bounds = new Rectangle(24, 276, 160, 42);
		((Control)nCButton).Click += delegate
		{
			try
			{
				Directory.CreateDirectory(Paths.McDir);
				Process.Start("explorer.exe", Paths.McDir);
			}
			catch
			{
			}
		};
		this.Controls.Add((Control)(object)nCButton);
		NCButton nCButton2 = new NCButton
		{
			Accent = true
		};
		((Control)nCButton2).Text = "ZAPISZ";
		((Control)nCButton2).Font = new Font("Segoe UI Semibold", 9.5f);
		((Control)nCButton2).Bounds = new Rectangle(300, 276, 196, 42);
		((Control)nCButton2).Click += delegate
		{
			int[] array3 = new int[7] { 2048, 3072, 4096, 6144, 8192, 12288, 16384 };
			int num = ((ListControl)ram).SelectedIndex;
			if (num < 0)
			{
				num = 2;
			}
			cfg.RamMb = array3[num];
			cfg.ShowConsole = console.Checked;
			cfg.Save();
			this.DialogResult = (DialogResult)1;
			this.Close();
		};
		this.Controls.Add((Control)(object)nCButton2);
		NCButton nCButton3 = new NCButton();
		((Control)nCButton3).Text = "ANULUJ";
		((Control)nCButton3).Font = new Font("Segoe UI Semibold", 9.5f);
		((Control)nCButton3).Bounds = new Rectangle(196, 276, 92, 42);
		((Control)nCButton3).Click += delegate
		{
			this.DialogResult = (DialogResult)2;
			this.Close();
		};
		this.Controls.Add((Control)(object)nCButton3);
	}
}
