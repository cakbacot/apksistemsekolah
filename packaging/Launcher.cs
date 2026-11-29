using System;
using System.Diagnostics;
using System.IO;
using System.Reflection;
using System.Windows.Forms;

[assembly: AssemblyTitle("Sistem Manajemen Administrasi SMP 259 Jakarta")]
[assembly: AssemblyDescription("Aplikasi Sistem Informasi Manajemen Sekolah Standalone")]
[assembly: AssemblyCompany("SMP Negeri 259 Jakarta")]
[assembly: AssemblyProduct("Sistem Manajemen Administrasi Sekolah")]
[assembly: AssemblyCopyright("Copyright (c) 2026")]
[assembly: AssemblyVersion("1.0.0.0")]
[assembly: AssemblyFileVersion("1.0.0.0")]

namespace AplikasiSekolahLauncher
{
    static class Program
    {
        [STAThread]
        static void Main(string[] args)
        {
            string baseDir = AppDomain.CurrentDomain.BaseDirectory.TrimEnd('\\', '/');
            string jarPath = Path.Combine(baseDir, "projectpemvis.jar");

            if (!File.Exists(jarPath))
            {
                MessageBox.Show(
                    "File utama aplikasi (projectpemvis.jar) tidak ditemukan di:\n" + jarPath,
                    "Aplikasi Sistem Sekolah",
                    MessageBoxButtons.OK,
                    MessageBoxIcon.Error);
                return;
            }

            string bundledJavaw = Path.Combine(baseDir, @"jre\bin\javaw.exe");
            string javaExe = File.Exists(bundledJavaw) ? bundledJavaw : "javaw.exe";

            try
            {
                ProcessStartInfo psi = new ProcessStartInfo();
                psi.FileName = javaExe;
                psi.WorkingDirectory = baseDir;
                psi.Arguments = string.Format(
                    "-Xms128m -Xmx512m -Dfile.encoding=UTF-8 \"-Dapp.home={0}\" -jar \"{1}\"",
                    baseDir,
                    jarPath);
                psi.UseShellExecute = false;
                psi.CreateNoWindow = true;
                Process.Start(psi);
            }
            catch (Exception ex)
            {
                MessageBox.Show(
                    "Gagal menjalankan Java Runtime aplikasi:\n" + ex.Message,
                    "Aplikasi Sistem Sekolah",
                    MessageBoxButtons.OK,
                    MessageBoxIcon.Error);
            }
        }
    }
}
