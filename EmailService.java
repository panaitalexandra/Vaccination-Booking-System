import javax.swing.*;//pachet pentru interfete grafice;ex JOptionPane
//restul pachetelor sunt importate pentry a scrie in fisier text
import java.io.BufferedWriter;//scrie mai efcient(in buffer)
import java.io.File;//pt lucru cu fisiere
import java.io.FileWriter;//scrie caractere in fisier
import java.io.IOException;//tratarea erorilor de tip IO
/**
 *
 * @author Panait Claudia-Alexandra
 */
public class EmailService {
    private final String fisierNotificari = "notificari.txt";//o variabila privata si finala adica nu poate fi modificata dupa ce este initializata
    //este bine sa fie finala pt ca este numele fisierului

    public void adaugaNotificare(String email, String centru) {
        //metoda publica ce scrie o notificare in fisier si afiseaza mesajgrafi pt utilizator
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(fisierNotificari, true))) {//deschide fisierul in mod de agaugare ,nu suprascrie
            //bufferwrite inchide automat resursele dupa bloc try si scrie mai eficient
            bw.write(email + ";" + centru);
            bw.newLine();

            JOptionPane.showMessageDialog(null,
                    "Vă informăm că au apărut locuri disponibile pentru programarea la vaccinare la " + centru + "\n" +
                            "Vă invităm să accesați aplicația noastră pentru a continua procesul de programare, selectând intervalul orar dorit.\n" +
                            "Mulțumim pentru implicarea dumneavoastră în procesul de vaccinare!",
                    "Notificare programare",
                    javax.swing.JOptionPane.INFORMATION_MESSAGE);
//afiseaza un mesaj informativ
        } catch (IOException e) {//daca apare o eroare la scrierea fisierului,o afiseaza in consola
            e.printStackTrace();
        }
    }
    public void scrieMail(String email) {//metoda care scrie adresele de email confirmate intr-un fisier
        File fisier = new File("emailProgramari.txt");//creeaza si numeste fisierului
        boolean exista = fisier.exists();//verifica daca fisierul exista deja

        try (FileWriter writer = new FileWriter(fisier, true)) {//deschide fisierul in mod de adaugare ca sa nu sterga ce era deja in el
            if (!exista)//daca fisierul nu exista,adauga un antet la inceput
                writer.write("Lista emailuri cu programarea confirmata\n");
            writer.write(email + "\n");//adauga adresa de email confirmata
        } catch (IOException e) {
            e.printStackTrace();//daca avem o eroare o detecteaza si o afiseaza
        }
    }

}
