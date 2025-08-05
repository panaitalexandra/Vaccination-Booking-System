/**
 *
 * @author Panait Claudia-Alexandra
 */
import javax.swing.*;//componente User Interface(Jbuton,Jlabel..)
import javax.swing.table.DefaultTableModel;//tabele
import java.io.*;//citeste,scrie fisierele
import java.time.format.TextStyle;//este folosita pentru a afisa textulu sub un anumit format
import java.awt.*;//Layouturi
import java.time.*;//tipuri de data si ora
import java.util.*;

public class FereastraProgramare extends JFrame{//clasa extinde Jframe adica clasa principala a aplicatiei
    private JLabel lblLunaAn;//text afisat pe ecran
    private JTable tabelProgramari;//tabel pentru afisare programari
    private DefaultTableModel modelTabel;//tabel
    private JComboBox<String> cbOre;//meniu de derulat
    private JButton bConfirma, bInapoi;//butoane
    private String centruVaccinare;
    private Locale localeRO = new Locale("ro", "RO");//Aceasta creează un obiect Locale pentru limba română și țara România.
    private Map<LocalDate, Integer> locuriDisponibilePeZile = new LinkedHashMap<>();//Aceasta definește o colecție care reține câte locuri sunt disponibile în fiecare zi.
    private JFrame f;//ferestra unde sa revina dupa programare
    private Beneficiar beneficiar;//persoana programata
    private CredentialeUtilizator user = CredentialeUtilizator.getInstance();//utilizator curent
    private EmailService EmailService;

    public FereastraProgramare(Beneficiar beneficiar, String centru) {//apeleaza al doilea constructor ,implicit programand luna urmatoare
        this(beneficiar, centru, YearMonth.now().plusMonths(1));
    }

    public FereastraProgramare(Beneficiar beneficiar, String centru, YearMonth lunaDisponibila) {
        super("Programare vaccinare - " + centru);//preia din clasa JFrame operatiile
        //Apelează constructorul clasei părinte (JFrame) și setează titlul ferestrei în bara de sus
        this.centruVaccinare = centru;//initializeaza variabilele din clasa
        this.beneficiar = beneficiar;

        incarcaLocuriDisponibileDinFisier(lunaDisponibila);//afiseaza locurile in luna respectiva
        locuriDisponibilePeZile = genereazaLocuriDisponibile(lunaDisponibila);//genereaza locurile disponibile
        setLayout(new BorderLayout(10, 10));//seteaza layoutul ferestrei cu spatiere de 10pix

        lblLunaAn = new JLabel(lunaDisponibila.getMonth().getDisplayName(TextStyle.FULL, localeRO) + " " + lunaDisponibila.getYear());
        lblLunaAn.setFont(new Font("Arial", Font.BOLD, 18));
        lblLunaAn.setHorizontalAlignment(SwingConstants.CENTER);
        add(lblLunaAn, BorderLayout.NORTH);
//afiseaza luna si anu sus centrat si cu bold

        modelTabel = new DefaultTableModel(new String[]{"Ziua", "Data", "Locuri disponibile"}, 0) {//creeaza un tabel cu 3 coloane
            @Override//suprascrie o metoda
            public boolean isCellEditable(int row, int column) {
                return false;
            }//suprascriem aceasta metoda pentru a nu putea edita nico celula
        };
        tabelProgramari = new JTable(modelTabel);
        tabelProgramari.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);//poate sa faca selectia unui rand

        incarcaTabelCuZile(lunaDisponibila);

        add(new JScrollPane(tabelProgramari), BorderLayout.CENTER);//afiseaza tabelul in centru cu o rotita de derulare

        cbOre = new JComboBox<>(new String[]{"08:00", "09:00", "10:00", "11:00", "14:00", "15:00", "16:00"});
        //creaza meniul de derulare pt alegerea ore
        JPanel pOre = new JPanel(new FlowLayout(FlowLayout.CENTER));
        pOre.add(new JLabel("Selectează ora:"));
        pOre.add(cbOre);

//creeaza 2 butoane
        bConfirma = new JButton("Confirmă programarea");
        bInapoi = new JButton("Înapoi");

        JPanel pJos = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));//grupeaza componente UI
        pJos.add(pOre);//alegerea orei o pune in ferestra
        pJos.add(bConfirma);//pune butonul de confirmare
        pJos.add(bInapoi);//pune butonul de inapoi

        add(pJos, BorderLayout.SOUTH);//afiseaza ferestra cu ora prog

        EmailService = new EmailService();//va salva emailul utilizatorului dupa confirmare

        bConfirma.addActionListener(e -> {
            confirmaProgramarea();//apeleaza metoda de confirmareprogramare

        });//ce se intampla daca este apasat butonul confirmare
//daca apasa butonul inapoi
        bInapoi.addActionListener(e -> {
            this.dispose();//ferestra curenta se inchide
            f = new FereastraMeniu(user.getUser());//se deschide fereastra meniu
            f.setSize(600, 400);
            f.setLocationRelativeTo(null);
            f.setVisible(true);
            f.setResizable(false);
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        });
//setrai ferestra programare
        setSize(500, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);//se inchide doar ferestra curenta nu toata aplicatia
    }

    private Map<LocalDate, Integer> genereazaLocuriDisponibile(YearMonth luna) {//o metoda privata care returneaza o data si un nr de locuri
        Map<LocalDate, Integer> locuri = new LinkedHashMap<>();//LinkedHashMap pastreaza ordinea de inserare,un
        for (int zi = 1; zi <= luna.lengthOfMonth(); zi++) {//un for de la prima zi pana la cate zile are luna
            int disponibile = (int)(Math.random() * 6);//imi genereaza un nr de locuri intre 0-5
            /*Math.random() → dă un număr real între 0.0 și 1.0
              Înmulțit cu 6 → intervalul devine 0.0 până 5.999
             (int) → taie partea zecimală → rezultatul final e între 0 și 5 inclusiv*/
            locuri.put(luna.atDay(zi), disponibile);//pune in fiecare zi a lunii cate locuri sunt disponibile
        }
        return locuri;// Returnează mapa creată (care conține toate zilele lunii și numărul de locuri pentru fiecare).
    }
    private void salveazaLocuriDisponibile() {
        File f = new File("locuriDisponibile_" + centruVaccinare + ".txt");//creaza un fisier nou
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(f))) {//deschide fisierul pentru scriere
            for (Map.Entry<LocalDate, Integer> entry : locuriDisponibilePeZile.entrySet()) {//Parcurge fiecare pereche cheie-valoare din mapa locuriDisponibilePeZile
                bw.write(entry.getKey().toString() + ";" + entry.getValue());//scrie in fisier o linie
                /*entry.getKey() -o data
                 entry.getValue() → nr. de locuri disponibile */
                bw.newLine();
            }
        } catch (IOException e) {//prinde si afiseaza orice eroare de tip IO
            e.printStackTrace();
        }
    }
    private void incarcaLocuriDisponibileDinFisier(YearMonth luna) {
        locuriDisponibilePeZile.clear();//goleste variabila
        File f = new File("locuriDisponibile_" + centruVaccinare + ".txt");
        if (!f.exists()) {//verifica daca fisierul  nu exista
            locuriDisponibilePeZile = genereazaLocuriDisponibile(luna);//apeleaza metoda care genereaza locuri
            salveazaLocuriDisponibile();//apeleaza metoda care salveaza locurile
            return;//opreste metoda cu return
        }
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {//deschide fisierul pentru citire
            String linie;
            while ((linie = br.readLine()) != null) {//cat timp se poate citi din fisier
                String[] parti = linie.split(";");//declara ; ca operator de separare
                if (parti.length == 2) {//verifica daca are data si loc
                    LocalDate data = LocalDate.parse(parti[0]);//o transforma in data locala
                    int nrLocuri = Integer.parseInt(parti[1]);//o transforma in int nr de locuri
                    locuriDisponibilePeZile.put(data, nrLocuri);//adauga data si locurile
                }
            }
        } catch (IOException e) { e.printStackTrace(); }
    }
    private void incarcaTabelCuZile(YearMonth luna) {//Metodă privată care primește ca parametru o lună (YearMonth) și umple tabelul vizual (JTable) cu datele din acea lună.
        modelTabel.setRowCount(0);//curata tabelul inainte sa il umple
        for (LocalDate data : locuriDisponibilePeZile.keySet()) {//parcurge fiecare zi care are locuri disponibile
            DayOfWeek ziSapt = data.getDayOfWeek();//extrage zilele din weekend
            String ziNume = ziSapt.getDisplayName(TextStyle.FULL, localeRO);//extrage ziua saptamanii
            int locuri = locuriDisponibilePeZile.get(data);//preia nr de locuri disponibile din acea zi
            modelTabel.addRow(new Object[]{ziNume, data.getDayOfMonth(), locuri});//adauga un rand nou in tabel cu urmatoarele 3 coloane
        }
    }

    private void confirmaProgramarea() {
        int randSelectat = tabelProgramari.getSelectedRow();//preia randul pe care l-a selectat
        if (randSelectat == -1) {//verifica daca utilizatorul a selectat un rand din tabel daca nu afiseaza mesaj
            JOptionPane.showMessageDialog(this, "Selectați o zi pentru programare!", "Eroare", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int locuri = (int) modelTabel.getValueAt(randSelectat, 2);//preia locurile disponibile din coloana 2
        if (locuri == 0) {//verifica ca sunt locuri disponibile
            JOptionPane.showMessageDialog(this, "Nu mai sunt locuri disponibile în ziua selectată.", "Eroare", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int zi = (int) modelTabel.getValueAt(randSelectat, 1);//preia ziua
        YearMonth luna = YearMonth.of(LocalDate.now().getYear(), LocalDate.now().getMonth());//luna curenta

        LocalDate dataSelectata = null;
        for (LocalDate d : locuriDisponibilePeZile.keySet()) {//parcurge toata luna si cauta ziua pe care a ales-o si o stocheaza
            if (d.getDayOfMonth() == zi) {
                dataSelectata = d;
                break;
            }
        }
//obtine ora selectata la care vrea sa faca programarea
        String ora = (String) cbOre.getSelectedItem();
        String oraSelectata = (String) cbOre.getSelectedItem();
        LocalTime oraS = LocalTime.parse(oraSelectata);

        Vaccin vaccin = Vaccin.alegeVaccin();//alege un vaccin
        LocalDate dataRapel = dataSelectata.plusDays(vaccin.getZilePanaLaRapel());//Calculează data rapelului în funcție de vaccin
        Programare p = new Programare(beneficiar, centruVaccinare, dataSelectata, oraS, vaccin);

        //incearca sa adauge in programari daca exista deja afiseaza mesaj
        ManagerProgramari manager = new ManagerProgramari();
        boolean adaugat = manager.adaugaProgramare(p);
        if (!adaugat) {
            JOptionPane.showMessageDialog(this, "Programarea există deja!", "Eroare", JOptionPane.ERROR_MESSAGE);
            return;
        }
        locuriDisponibilePeZile.put(dataSelectata, locuri - 1);//scade un loc in ziua selectata
        salveazaLocuriDisponibile();//salveaza noul map in fisier
        incarcaTabelCuZile(YearMonth.from(dataSelectata));//reincarca tabelul pt a afisa noile date

//dupa programare afiseaza un mesaj de confirmare
        String mesaj = "Destinatar: " + user.getUser() + "\nConfirmare programare pentru beneficiarul înregistrat în sistem\n" +
                "Nume: " + beneficiar.getPersoana().getNume() + " " + beneficiar.getPersoana().getPrenume() + "\n" +
                "Centru vaccinare: " + centruVaccinare + "\n" +
                "Data: " + dataSelectata + " (" + dataSelectata.getDayOfWeek().getDisplayName(TextStyle.FULL, localeRO) + ")\n" +
                "Ora: " + ora + "\n" +
                "Vaccin: " + vaccin.getNume() + "\n" +
                "Rapel: " + dataRapel + " (" + dataRapel.getDayOfWeek().getDisplayName(TextStyle.FULL, localeRO) + ")\n\n" +
                "Vă mulțumim pentru programare!";

        JOptionPane.showMessageDialog(this, mesaj, "Email confirmare programare", JOptionPane.INFORMATION_MESSAGE);
        EmailService.scrieMail(user.getUser());//apeleaza metoda din scrieMail pt a trimite email de confirmare
//inchide fereastra si se intoarce in ferestra meniu
        this.dispose();
        f = new FereastraMeniu(user.getUser());
        f.setSize(600, 400);//
        f.setLocationRelativeTo(null);
        f.setVisible(true);
        f.setResizable(false);
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

}
