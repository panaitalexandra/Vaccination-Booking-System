import java.awt.*;
import javax.swing.*;
import java.awt.event.*;
import java.io.*;
/**
 * Clasa FereastraProfil pentru completarea profilului unui beneficiar
 * Aceasta etapa este obligatorie inainte ca un utilizator sa poata fi adaugat in lista de beneficiari si ulterior programat pentru vaccinare
 *
 * @author Panait Claudia-Alexandra
 */
public class FereastraProfil extends JFrame {
    private JLabel lNume, lPrenume, lCnp, lSerie, lNumar, lOption, lJudet, lLocalitate;
    private JTextField tNume, tPrenume, tCnp, tSerie, tNumar;
    private JButton bFinal;
    private JCheckBox cbOption;
    private JComboBox<String> cbJudet, cbLocalitate;

    /// Referință către fereastra principală pentru a putea comunica cu ea și
    /// apela metoda adaugaBeneficiarInTabel(Beneficiar b) pentru a transmite datele completat
    private FereastraMeniu f;

    /// Obiect Beneficiar creat pe baza datelor introduse în profil
    private Beneficiar b;

    public FereastraProfil(FereastraMeniu f) { /// Constructorul primeste paramatrul pentru a se realiza comunicarea intre cele doua ferestre
        super("Completare profil");
        this.f = f;  /// Salvează referința pentru a putea apela metode din fereastra principală

        lNume = new JLabel("   Nume: ");
        lPrenume = new JLabel("   Prenume: ");
        lCnp = new JLabel("   CNP: ");        
        lSerie = new JLabel("   Serie: ");    
        lNumar = new JLabel("   Număr: ");
        lJudet = new JLabel("   Județ: ");
        lLocalitate = new JLabel("   Localitate: ");    
        
        cbJudet = new JComboBox();    
        cbLocalitate = new JComboBox();
        lOption = new JLabel("Sunt persoană cu dizabilități");
        
        tNume = new JTextField(30);
        tPrenume = new JTextField(10);
        tCnp = new JTextField(10);
        tSerie = new JTextField(10);
        tNumar = new JTextField(10);
        
        cbOption = new JCheckBox(); /// Fara text intre (), deci doar casuta de bifat (se puteau unii)
        
        var pInfo = new JPanel(new GridLayout(8,2,10,10));
        pInfo.add(lNume);       pInfo.add(tNume);
        pInfo.add(lPrenume);    pInfo.add(tPrenume);
        pInfo.add(lCnp);        pInfo.add(tCnp);
        pInfo.add(lSerie);      pInfo.add(tSerie);
        pInfo.add(lNumar);      pInfo.add(tNumar);
        pInfo.add(lJudet);      pInfo.add(cbJudet);        
        pInfo.add(lLocalitate); pInfo.add(cbLocalitate);
        this.add(pInfo, BorderLayout.NORTH);
        
        var pOption = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pOption.add(cbOption);
        pOption.add(lOption);
        this.add(pOption);
                
        bFinal = new JButton("Completează Profil");
        var pOptions = new JPanel(new FlowLayout(FlowLayout.CENTER));
        pOptions.add(bFinal);
        this.add(pOptions, BorderLayout.SOUTH);

        /// Asociem un ascultător de evenimente butonului, pentru a prelua click-ul
        bFinal.addActionListener(new ButtonListener());

        /** Odata ce un judet este selectat din lista derulanta, aplicatia incearca sa incarce automat localitatile aferente dintr-un fisier text specific acelui judet (de exemplu, „judConstanta.txt”).
         *  Acest fisier exista in directorul aplicatiei si contine cate o localitate pe linie. Daca fisierul nu este gasit sau nu poate fi citit, iar lista cu localitati ramane inactiva,
         *  impiedicand astfel selectarea unei localitati si, implicit, finalizarea profilului */

        incarcaJudete();
    }
    /**
     * Metodă ce încarcă județele ( hardcodate anterior in fisier ) în combo box
     * Se adaugă un ascultător pentru a încărca localitățile în funcție de județul selectat
     */
    private void incarcaJudete() {
        String[] judete = {"Constanta", "Ialomita", "Tulcea", "Calarasi", "Braila", "Ilfov"};///hardcoded
        for (String judet : judete)
            cbJudet.addItem(judet);  /// Adăugăm fiecare județ în combo box

        /// Ascutator intern cu functie lambda pentru actualizare
        /// Când se schimbă județul selectat, se încarcă localitățile corespunzătoare
        cbJudet.addActionListener(e -> {
            String judetSelectat = (String) cbJudet.getSelectedItem();
            incarcaLocalitati(judetSelectat);
        });
    }
    /**
     * Metodă ce încarcă localitățile corespunzătoare județului selectat dintr-un fișier txt  "jud<judetSelectat>.txt"
     * Dacă fișierul lipsește, combo box-ul localități va fi dezactivat
     * Combo box-ul pentru localități cbLocalitate este inactiv  în mod implicit
     */
    private void incarcaLocalitati(String judet) {
        cbLocalitate.removeAllItems();/// Curățare explicită a listei curente de localități
        String numeFisier = "jud" + judet + ".txt";
        File fisierLocalitati = new File(numeFisier);
    
        try (BufferedReader br = new BufferedReader(new FileReader(fisierLocalitati))) {
            String linie;
            while ((linie = br.readLine()) != null)
                cbLocalitate.addItem(linie); /// Adaugăm localitățile una cate una de pe fiecare linie pentru județul selectat
            cbLocalitate.setEnabled(true);  /// Activăm combo box-ul localități
        } catch (IOException ex) {
            ex.printStackTrace();
            cbLocalitate.setEnabled(false);/// Prindem eroarea in cazul fisierului lipsa
        }
    }
    /**
     * Clasa internă pentru gestionarea evenimentului apăsării butonului Completează Profil
     * Preia datele din câmpuri, validează și apoi creează un obiect Beneficiar
     * Dacă validarea este OK, adaugă beneficiarul în fereastra principală
     */
    private class ButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            /// Preluăm datele introduse în câmpuri
            String nume = tNume.getText();
            String prenume = tPrenume.getText();
            String cnp = tCnp.getText();
            String serie = tSerie.getText();
            String numar = tNumar.getText();
            String judet = (String) cbJudet.getSelectedItem();
            String localitate = (String) cbLocalitate.getSelectedItem();

            /// Verificăm dacă toate câmpurile sunt completate
            if (nume.isEmpty() || prenume.isEmpty() || cnp.isEmpty() || serie.isEmpty() || numar.isEmpty() || judet.isEmpty() || localitate.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Completați toate câmpurile pentru a putea continua!");
                return;
            }

            /// Validăm CNP
            if (cnp.length() < 13) {
                JOptionPane.showMessageDialog(null, "CNP-ul trebuie să conțină 13 caractere!");
                return;
            }
            /// Determinăm textul pentru dizabilități în funcție de checkbox
            String dizabilitati = cbOption.isSelected() ? "Persoană cu dizabilități" : "Persoană fără dizabilități";

            /// Creăm obiectul Beneficiar cu datele introduse
            b = new Beneficiar(nume, prenume, cnp, serie, numar, judet, localitate, dizabilitati);

            if (b.calculeazaVarsta(cnp) >= 17) {
                /// Dacă are vârsta minimă, adăugăm beneficiarul în tabelul din fereastra principală
                f.adaugaBeneficiarInTabel(b);

                /// Mesaj de confirmare
                JOptionPane.showMessageDialog(null, "Profil completat! Ați fost adaugat în lista de beneficiari.");

                FereastraProfil.this.dispose();

                f.setSize(600, 400);
                f.setLocationRelativeTo(null);
                f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                f.setResizable(false);
                f.setVisible(true);
            } else {  /// Dacă vârsta este sub 17 ani, afișăm un mesaj de avertizare
                JOptionPane.showMessageDialog(null, "Doar persoanele de peste 16 ani pot să-și înregistreze o programare la vaccinarea anti-COVID19.");
                return;
            }
        }
    }
}