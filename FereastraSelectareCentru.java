import javax.swing.*;
import java.awt.*;
import java.io.*;
import javax.swing.table.*;
/**
 * Fereastra care permite selectarea unui centru de vaccinare
 * și înregistrarea utilizatorului pe lista de așteptare
 *
 * @author Panait Claudia-Alexandra
 */
public class FereastraSelectareCentru extends JFrame {
    private JTable tabelCentre;
    private DefaultTableModel modelTabel;
    private JButton bInregistreaza, bInapoi;
    private Beneficiar beneficiar;    /// Beneficiarul curent

    /// Serviciu pentru trimiterea notificărilor pe email
    private EmailService notificator = new EmailService();

    /// Fereastra următoare care se va deschide
    private JFrame f;

    /// Datele utilizatorului logat (singleton)
    private CredentialeUtilizator user = CredentialeUtilizator.getInstance();

    /// Temporizator pentru notificare
    private Timer timer;

    /// Constructorul ferestrei, primește județul ales și beneficiarul
    public FereastraSelectareCentru(String judet, Beneficiar b) {
        super("Centre vaccinare - " + judet);
        this.beneficiar = b;
        notificator = new EmailService();

        modelTabel = new DefaultTableModel(new String[]{"Nume Centru"}, 0);
        tabelCentre = new JTable(modelTabel);

        /// Adaugăm tabelul într-un scroll pane pentru derulare
        JScrollPane scroll = new JScrollPane(tabelCentre);

        bInregistreaza = new JButton("Înregistrează-te pe lista de așteptare");
        bInapoi = new JButton("Înapoi");

        /// Panou superior cu tabelul
        var pUp = new JPanel(new BorderLayout());
        pUp.add(scroll, BorderLayout.CENTER);
        add(pUp);

        /// Panou inferior cu butoane
        var pDown = new JPanel(new BorderLayout());
        pDown.setLayout(new FlowLayout());
        pDown.add(bInregistreaza);
        pDown.add(bInapoi);
        add(pDown, BorderLayout.SOUTH);

        /// Încărcăm centrele disponibile în tabel, din fișierul specific județului
        incarcaCentre(judet);

        /// Ascultător buton cu funcție lambda
        bInregistreaza.addActionListener(e -> {
            int index = tabelCentre.getSelectedRow();  /// Verificăm dacă un centru a fost selectat
            if (index == -1) {
                JOptionPane.showMessageDialog(this, "Selectează unul dintre centrele disponibile!");
                return;
            }

            /// Obținem datele beneficiarului și numele centrului selectat
            String numeCentru = (String) modelTabel.getValueAt(index, 0);
            String nume = beneficiar.getPersoana().getNume();
            String prenume = beneficiar.getPersoana().getPrenume();

            /// Dacă nu este deja pe listă, îl adaugăm
            if (!esteInListaAsteptare(nume, prenume, numeCentru)) {
                inregistreazaInListaAsteptare(nume, prenume, numeCentru);
                JOptionPane.showMessageDialog(this, "Te-ai înregistrat pe lista de așteptare la centrul: " + numeCentru);
                this.dispose();

                f = new FereastraMeniu(user.getUser());
                f.setSize(600, 400);//
                f.setLocationRelativeTo(null);
                f.setVisible(true);
                f.setResizable(false);
                f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

                /// Inițializăm temporizatorul ce trimite notificarea după 400 ms (funcție lambda)
                timer = new Timer(400, x -> {
                    notificator.adaugaNotificare(beneficiar.getPersoana().getCNP(), numeCentru);
                    timer.stop();  /// Oprește timerul după prima execuție
                });

                timer.start(); /// Pornim timerul
            }
            else /// Dacă este deja pe listă, oferă opțiunea de programare directă
            {
                    int opt = JOptionPane.showConfirmDialog(this,
                            "Ești deja înregistrat pe lista de așteptare la acest centru.\n" +
                                    "Dorești să confirmi programarea?",
                            "Confirmare programare",
                            JOptionPane.YES_NO_OPTION);

                    if (opt == JOptionPane.YES_OPTION) {
                        FereastraProgramare fProg = new FereastraProgramare(b, numeCentru);
                        fProg.setSize(600, 400);
                        fProg.setLocationRelativeTo(null);
                        fProg.setResizable(false);
                        fProg.setVisible(true);
                        this.dispose();
                    }
                }
        });

        /// Ascultător buton cu funcție lambda
        bInapoi.addActionListener(e -> {
            FereastraSelectareCentru.this.dispose();

            var f = new FereastraFiltrareCentre(beneficiar);
            f.setSize(300, 180);
            f.setLocationRelativeTo(null);
            f.setVisible(true);
            f.setResizable(false);
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        });
    }

    /// Încărcăm centrele din fișierul corespunzător județului selectat
    private void incarcaCentre(String judet) {
        String numeFisier = "centre" + judet + ".txt";
        File fisierLocalitati = new File(numeFisier);

        try (BufferedReader br = new BufferedReader(new FileReader(fisierLocalitati))) {
            String linie;
            while ((linie = br.readLine()) != null) {
                String numeCentru = linie.trim();
                modelTabel.addRow(new Object[]{numeCentru});
            }
        } catch (IOException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Eroare");
        }
    }

    /// Verificăm dacă un beneficiar este deja înregistrat în fișier
    private boolean esteInListaAsteptare (String nume, String prenume, String centru){
        File f = new File("listaAsteptare.txt");
        if (!f.exists()) return false;

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String linie;
            while ((linie = br.readLine()) != null) {
                String[] parti = linie.split(";");
                if (parti.length == 3)
                    if (parti[0].equals(nume) && parti[1].equals(prenume) && parti[2].equals(centru))
                        return true;
            }
        } catch (IOException e) { e.printStackTrace(); }
        return false;
    }

    /// Scriem datele beneficiarului în fișier
    private void inregistreazaInListaAsteptare (String nume, String prenume, String centru){
        try (FileWriter fw = new FileWriter("listaAsteptare.txt", true);
             BufferedWriter bw = new BufferedWriter(fw)) {
            bw.write(nume + ";" + prenume + ";" + centru);
            bw.newLine();
        } catch (IOException e) { e.printStackTrace(); }
    }
}
