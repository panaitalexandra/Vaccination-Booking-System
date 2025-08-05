/**
 * Clasa FereastraMeniu - fereastra principală a aplicației de vaccinare
 * Afișează lista beneficiarilor, permite vizualizarea detaliilor unui beneficiar,
 * adăugarea de noi profiluri, programarea pentru vaccinare sau ștergerea unei programări existente
 *
 * @author Panait Claudia-Alexandra
 */
import java.awt.*;
import java.awt.event.*;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import javax.swing.*;
import javax.swing.table.*;
import java.util.List;

public class FereastraMeniu extends JFrame {
    private JFrame f; /// Folosită pentru deschiderea ferestrei de filtrare centre
    private JLabel lNume, lPrenume, lCnp, lSerie, lNumar, lJudet, lLocalitate, lVarsta, lRisc, lDizabilitati;/// FereastraDetalii interna - bVizualizeaza
    private JButton bVizualizeaza, bProgrameaza, bStergeProgramare, bAdaugaProfil;
    private JTable tabelBeneficiari;
    private DefaultTableModel modelTabel;
    private ManagerBeneficiari managerBeneficiari;
    private ManagerProgramari managerProgramari;
    private ManagerListaAsteptare managerListaAsteptare;
    private String emailUtilizator;

    public FereastraMeniu(String emailUtilizator) {
        super("Aplicație Vaccinare");
        this.emailUtilizator = emailUtilizator;

        /// Inițializare manageri
        managerBeneficiari = ManagerBeneficiari.getInstance(emailUtilizator);
        managerProgramari = new ManagerProgramari();
        managerListaAsteptare = ManagerListaAsteptare.getInstance();

        managerListaAsteptare.incarcaDinFisier("listaAsteptare.txt");

        /// Modelul tabelului cu 3 coloane
        modelTabel = new DefaultTableModel(new String[]{"Nume", "Prenume", "CNP"}, 0);
        tabelBeneficiari = new JTable(modelTabel);
        JScrollPane scrollPane = new JScrollPane(tabelBeneficiari);
        scrollPane.setPreferredSize(new Dimension(350, 300));

        /// Încărcăm tabelul cu posibilii beneficiarii existenți
        for (Beneficiar b : managerBeneficiari.getLista()) 
            modelTabel.addRow(new Object[]{b.getPersoana().getNume(), b.getPersoana().getPrenume(), b.getPersoana().getCNP() } );

        /// Panoul ce contine tabelul
        JPanel pList = new JPanel(new BorderLayout());
        pList.add(new JLabel("Listă Beneficiari"), BorderLayout.NORTH);
        pList.add(scrollPane, BorderLayout.CENTER); /// Contine tabelul

        /// Panoul cu butoane
        JPanel pOptions = new JPanel(new GridLayout(4,1,0,30));
        bAdaugaProfil = new JButton("Adaugă Profil");
        bVizualizeaza = new JButton("Vizualizează");
        bProgrameaza = new JButton("Programează");
        bStergeProgramare = new JButton("Șterge programarea");
        
        pOptions.add(bVizualizeaza);
        pOptions.add(bProgrameaza);
        pOptions.add(bStergeProgramare);
        pOptions.add(bAdaugaProfil);

        /// Layout general al ferestrei
        /// Asezarea cu FlowLayout de la stanga permite celor daca panouri verticale sa fie vizualizate pe doua coloane, desi sunt pe acelasi rand
        getContentPane().setLayout(new FlowLayout(FlowLayout.LEFT, 30, 30)); /// Prelucrare directa a containerului interior panoului
        add(pList);
        add(pOptions);

        /// Ascultători pentru butoane
        bVizualizeaza.addActionListener(new ButtonListener());
        bProgrameaza.addActionListener(new ButtonListener());
        bStergeProgramare.addActionListener(new ButtonListener());

        /// Butonul pentru adăugare profil cu functie lambda
        bAdaugaProfil.addActionListener(e -> {
            if(managerBeneficiari.poateAdaugaBeneficiar()) { /// Dacă există mai puțin de 10 beneficiari în listă
                FereastraProfil fProfil = new FereastraProfil(FereastraMeniu.this);
                fProfil.setSize(600, 400);
                fProfil.setLocationRelativeTo(null);
                fProfil.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
                fProfil.setVisible(true);
            }
            else
                JOptionPane.showMessageDialog(null, "Ați atins limita de 10 beneficiari înregistrați.");

        });

    }
     private class ButtonListener implements ActionListener {
        private int index;/// Va deveni rândul  selectat din interiorul tabelului
        @Override
        public void actionPerformed(ActionEvent e) {

            /// Vizualizează detalii beneficiar
            if(e.getSource() == bVizualizeaza)
            {
                index = tabelBeneficiari.getSelectedRow(); /// Indexul rândului selectat din tabel
                if (index == -1) { /// Dacă nu a fost selectat niciun rând
                    JOptionPane.showMessageDialog(FereastraMeniu.this, "Selectează un beneficiar din tabel");
                    return;
                }

                Beneficiar b = managerBeneficiari.getLista().get(index); /// Obținem obiectul Beneficiar corespunzător rândului selectat
                ActIdentitate act = b.getPersoana().getCarteIdentitate(); /// Obținem actul de identitate asociat beneficiarului

                /// Extragem datele din actul de identitate, dacă există, altfel le setează ca "necunoscute"
                String serie = (act != null && act.getSerie() != null) ? act.getSerie() : "necunoscută";
                String numar = (act != null && act.getNumar() != null) ? act.getNumar() : "necunoscut";
                String judet = (act != null && act.getJudet() != null) ? act.getJudet() : "necunoscut";
                String localitate = (act != null && act.getLocalitate() != null) ? act.getLocalitate() : "necunoscut";

                /// Creăm o fereastră modală/secundară pentru afișarea detaliilor beneficiarului
                JDialog FereastraDetalii = new JDialog(FereastraMeniu.this, "Detalii beneficiar", true);
                JPanel pInfo = new JPanel(new GridLayout(0, 1, 10, 10));

                lNume = new JLabel("   Nume: " + b.getPersoana().getNume());
                lPrenume = new JLabel("   Prenume: " + b.getPersoana().getPrenume());
                lCnp = new JLabel("   CNP: " + b.getPersoana().getCNP());
                lSerie = new JLabel("   Serie: " + serie);
                lNumar = new JLabel("   Număr: " + numar);
                lJudet = new JLabel("   Județ: " + judet);
                lLocalitate = new JLabel("   Localitate: " + localitate);
                lVarsta = new JLabel("   Vârstă: " + b.getVarsta());
                lRisc = new JLabel("   Grupă de risc: " + b.getCategoriaRisc());
                lDizabilitati = new JLabel( "   " + b.estePersoanaCuDizabilitati());
                
                pInfo.add(lNume);
                pInfo.add(lPrenume);
                pInfo.add(lCnp);
                pInfo.add(lSerie);
                pInfo.add(lNumar);
                pInfo.add(lJudet);
                pInfo.add(lLocalitate);
                pInfo.add(lVarsta);                        
                pInfo.add(lRisc);
                pInfo.add(lDizabilitati);
                FereastraDetalii.add(pInfo);

                JPanel pButton = new JPanel(new FlowLayout(FlowLayout.CENTER));
                JButton bInapoi = new JButton("Inapoi");/// Buton pentru închidere
                pButton.add(bInapoi);
                FereastraDetalii.add(pButton, BorderLayout.SOUTH);

                bInapoi.addActionListener(e2 -> FereastraDetalii.dispose());
                
                FereastraDetalii.setSize(400, 450);
                FereastraDetalii.setLocationRelativeTo(null);
                FereastraDetalii.setResizable(false);
                FereastraDetalii.setVisible(true);
            }
            else /// Buton Programează
                if(e.getSource() == bProgrameaza)
                {
                    index = tabelBeneficiari.getSelectedRow();
                    if (index == -1) {
                        JOptionPane.showMessageDialog(FereastraMeniu.this, "Selectează un beneficiar pentru programare.");
                        return;
                    }
                    Beneficiar b = managerBeneficiari.getLista().get(index); /// Obținem obiectul Beneficiar corespunzător rândului selectat
                    FereastraMeniu.this.setVisible(false); /// Ascundem fereastra curentă

                    boolean continuaInMeniu = false; /// Variabilă pentru a decide dacă revenim în meniu sau nu

                    if (esteInProgramari(b)) { /// Verificăm dacă beneficiarul are deja o programare
                        FereastraMeniu.this.setVisible(true); /// Daca da, reafișam fereastra principală
                        JOptionPane.showMessageDialog(FereastraMeniu.this, "Beneficiarul are deja o programare înregistrată.");
                        continuaInMeniu = true; /// Setam variabila de control pentru a rămâne în meniu
                    }

                    /// Dacă beneficiarul este pe lista de așteptare
                    if (esteInListaAsteptare(b)) {
                        String centru = centruDinLista(b); /// Obținem numele centrului în care este înscris beneficiarul

                            /// Daca da, îl trimite direct către programare
                            FereastraProgramare fProg = new FereastraProgramare(b, centru);

                            fProg.setSize(600, 400);
                            fProg.setLocationRelativeTo(null);
                            fProg.setVisible(true);

                            /// După programare, îl șterge din lista de așteptare
                            String cnp = b.getPersoana().getCNP();
                            managerListaAsteptare.stergeBeneficiar(centru, cnp); /// Ștergem beneficiarul din lista
                            managerListaAsteptare.salveazaInFisier("listaAsteptare.txt");

                    }
                    else {
                        /// Dacă nu este în lista de așteptare și nu e deja programat, îl trimite la filtrarea centrelor
                        if (!continuaInMeniu) {
                            f = new FereastraFiltrareCentre(b);
                            f.setSize(300, 180);
                            f.setLocationRelativeTo(null);
                            f.setVisible(true);
                            f.setResizable(false);
                            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                        } else
                            FereastraMeniu.this.setVisible(true); /// Revenim la meniu
                    }
                }
                else /// Buton Sterge programarea
                {
                    index = tabelBeneficiari.getSelectedRow();
                    if (index == -1) {
                        JOptionPane.showMessageDialog(FereastraMeniu.this, "Selectează un beneficiar pentru a sterge programarea!");
                        return;
                    }
                    /// Obținem obiectul beneficiarului selectat
                    Beneficiar b = managerBeneficiari.getLista().get(index);

                    /// Obținem lista de programări pentru acel beneficiar
                    List<Programare> programari = managerProgramari.getProgramariPentruBeneficiar(b);

                    /// Dacă nu se găsețâște nicio programare, anunțăm utilizatorul
                    if (programari == null || programari.isEmpty()) {
                        JOptionPane.showMessageDialog(FereastraMeniu.this, "Beneficiarul nu are nicio programare înregistrată.");
                        return;
                    }
                    /// Preluăm programarea ppresupunând că există cel mult una
                    Programare p = programari.get(0);

                    /// Extragem detaliile programării pentru afișarea mesajului de confirmare
                    String centru = p.getCentruVaccinare();
                    String data = p.getData().toString();
                    String ora = p.getOra().toString();

                    /// Construim mesajul de confirmare pentru utilizator
                    String mesaj = "Ești sigur că vrei să anulezi programarea pentru Beneficiarul "
                            + b.getPersoana().getNume() + " " + b.getPersoana().getPrenume() + "\n"
                            + " de la " + centru
                            + " din intervalul " + data + " Ora " + ora
                            + "?\nAtenție! Se vor anula inclusiv programările pentru rapeluri!";

                    /// Opțiunile posibile în fereastra de confirmare - butoane personalizate
                    String[] optiuni = {"Confirmă", "Renunță"};

                    /// Afișăm dialogul de confirmare și reținem opțiunea aleasă
                    int confirm = JOptionPane.showOptionDialog(
                            FereastraMeniu.this,
                            mesaj,
                            "Confirmare anulare",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.QUESTION_MESSAGE,
                            null,
                            optiuni,
                            optiuni[1]
                    );

                    /// Dacă utilizatorul confirmă ștergerea
                    if (confirm == JOptionPane.YES_OPTION) {
                        /// Se șterge programarea beneficiarului din sistem
                        boolean sters = managerProgramari.stergeProgramare(b);

                        /// Dacă ștergerea a fost realizată cu succes
                        if (sters) {
                            /// Se caută și ștergerea din lista de așteptare
                            String cnp = b.getPersoana().getCNP();
                            centru = null;

                            /// Cautăm centrul în care beneficiarului era pe lista de așteptare
                            for (String c : managerListaAsteptare.getCentre())
                                if (managerListaAsteptare.esteInLista(c, cnp)) {
                                    centru = c;
                                    break;
                                }

                            /// Dacă a fost găsit într-un centru, se șterge și din lista de așteptare
                            if (centru != null) {
                                managerListaAsteptare.stergeBeneficiar(centru, cnp);
                                managerListaAsteptare.salveazaInFisier("listaAsteptare.txt");
                                System.out.println("Beneficiarul a fost eliminat din lista de așteptare pentru centrul: " + centru);
                            }
                            /// Notificăm utilizatorul despre succesul operației
                            JOptionPane.showMessageDialog(FereastraMeniu.this, "Programarea a fost ștearsă cu succes.");
                        }
                        else /// Dacă ștergerea a eșuat, se afișează un mesaj de eroare
                            JOptionPane.showMessageDialog(FereastraMeniu.this, "Eroare la ștergerea programării.");
                    }
                }
        }
    }

    public void adaugaBeneficiarInTabel(Beneficiar b) {
        /// Încercăm să adaugăm beneficiarul în managerul de beneficiari
        if (managerBeneficiari.adaugaBeneficiar(b)) {

            /// Dacă adăugarea a fost reușită, se adaugă o linie în tabelul vizibil din interfața grafică
            modelTabel.addRow(new Object[]{
                    b.getPersoana().getNume(),         /// Coloana 1: Nume
                    b.getPersoana().getPrenume(),      /// Coloana 2: Prenume
                    b.getPersoana().getCNP()           /// Coloana 3: CNP
            });

            /// Se salvează persistent lista actualizată în fișier
            managerBeneficiari.salveaza();
        }
    }

    /// Verificăm dacă un beneficiar se află deja în fișierul cu programări
    private boolean esteInProgramari(Beneficiar b){
        File f = new File("programari.txt");

        /// Dacă fișierul nu există, returnează false deoarece implicit nu e în programări
        if (!f.exists()) return false;

        /// Obținem CNP-ul beneficiarului pentru a-l căuta în fișier
        String cnp = b.getPersoana().getCNP();

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String linie;
            while ((linie = br.readLine()) != null) {
                String[] parti = linie.split(";"); /// Formatul: nume;prenume;cnp;...
                if (parti.length >= 3) {
                    String cnpDinFisier = parti[2].trim();

                    /// Dacă CNP-ul din fișier corespunde cu cel al beneficiarului, acesta este deja programat
                    if (cnp.equals(cnpDinFisier))
                        return true;
                }
            }
        } catch (IOException e) { e.printStackTrace(); }

        /// Dacă nu s-a găsit CNP-ul în fișier, returnează false, deci nu e în programări
        return false;
    }

    private boolean esteInListaAsteptare(Beneficiar b) {
        File f = new File("listaAsteptare.txt");

        /// Dacă fișierul nu există, returnează false deoarece implicit nu e în listă
        if (!f.exists()) return false;

        /// Obținem numele beneficiarului
        String nume = b.getPersoana().getNume().trim();

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String linie;
            while ((linie = br.readLine()) != null) {
                String[] parti = linie.split(";"); /// Format: nume;prenume;centru
                if (parti.length >= 1) {
                    String numeDinFisier = parti[0].trim();

                    /// Comparăm numele beneficiarului cu cel din fișier
                    if (nume.equals(numeDinFisier))
                        return true; // Beneficiarul este deja în listă
                }
            }
        } catch (IOException e) { e.printStackTrace(); }

        /// Dacă nu s-a găsit în listă, returnează false
        return false;
    }

    /// Returnează centrul de vaccinare asociat beneficiarului din lista de așteptare, dacă există
    private String centruDinLista(Beneficiar b) {
        File f = new File("listaAsteptare.txt");

        if (!f.exists()) return null; // Dacă fișierul nu există

        /// Obținem numele și prenumele beneficiarului
        String nume = b.getPersoana().getNume();
        String prenume = b.getPersoana().getPrenume();

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String linie;
            while ((linie = br.readLine()) != null) {
                String[] parti = linie.split(";"); /// Format: nume;prenume;centru
                if (parti.length == 3)
                    /// Comparăm numele și prenumele beneficiarului cu cele din fișier
                    if (parti[0].equals(nume) && parti[1].equals(prenume))
                        return parti[2]; /// Returnăm centrul găsit
            }
        } catch (IOException e) { e.printStackTrace(); }

        /// Dacă nu s-a găsit beneficiarul în fișier, returnează null
        return null;
    }
}