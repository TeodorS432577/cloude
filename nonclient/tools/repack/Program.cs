using System;
using System.IO;
using System.Linq;
using Mono.Cecil;

// uzycie: repack <wejscie.exe> <wyjscie.exe> <katalog_z_jarami>
// Podmienia osadzone zasoby NonClient.Mod.<wersja>.jar na pliki z katalogu (te same nazwy).
class Program
{
    static int Main(string[] a)
    {
        var rp = new ReaderParameters { ReadWrite = false, InMemory = true };
        using var module = ModuleDefinition.ReadModule(a[0], rp);
        int replaced = 0;
        for (int i = 0; i < module.Resources.Count; i++)
        {
            if (module.Resources[i] is EmbeddedResource er)
            {
                string file = Path.Combine(a[2], er.Name);
                if (!File.Exists(file)) { Console.WriteLine("BRAK " + er.Name); return 2; }
                byte[] data = File.ReadAllBytes(file);
                module.Resources[i] = new EmbeddedResource(er.Name, er.Attributes, data);
                Console.WriteLine($"{er.Name}: {er.GetResourceData().Length} -> {data.Length}");
                replaced++;
            }
        }
        module.Write(a[1]);
        Console.WriteLine("podmieniono: " + replaced);
        return 0;
    }
}
