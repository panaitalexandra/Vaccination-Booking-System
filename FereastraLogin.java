import java.awt.*;
import javax.swing.*;
import java.awt.event.*;
/**
 * Prima fereastra ce permite crearea unui nou cont sau conectarea utilizatorului la un cont existent
 * Aceasta indeplineste doua functionalitati: Autentificare si Inregistrare
 *
 * @author Panait Claudia-Alexandra
 */
public class FereastraLogin extends JFrame {
    private JFrame f;
    private JLabel lUser, lPassword;
    private JTextField tUser;
    private JPasswordField tPassword;
    private JButton bLogin, bSignup;
    private ManagerUtilizatori managerUtilizatori; /// singleton pentru gestionarea utilizatorilor
    private CredentialeUtilizator user = CredentialeUtilizator.getInstance(); /// singleton cu credentialele active
    
    public FereastraLogin(){
        super("Conectare utilizator");
        tUser = new JTextField(20);
        tPassword = new JPasswordField(10);
        lUser = new JLabel("    Username: ");
        lPassword = new JLabel("    Parola: ");

        /// Panou pentru username și parolă
        var pInfo = new JPanel(new GridLayout(2,2,10,10));
        pInfo.add(lUser);
        pInfo.add(tUser);
        pInfo.add(lPassword);
        pInfo.add(tPassword);
        this.add(pInfo, BorderLayout.NORTH);
                
        bLogin = new JButton("Autentificare");
        bSignup = new JButton("Inregistrare");

        /// Panou pentru butoane
        var pOptions = new JPanel(new FlowLayout(FlowLayout.CENTER));
        pOptions.add(bLogin);
        pOptions.add(bSignup);
        this.add(pOptions, BorderLayout.CENTER);

        /// Atașare ascultători pentru butoane
        bLogin.addActionListener(new ButtonListener());
        bSignup.addActionListener(new ButtonListener());

        /// Inițializare singleton manager utilizatori
        managerUtilizatori = ManagerUtilizatori.getInstance(); 

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack(); /// Ajustarea automată a dimensiunii
        setLocationRelativeTo(null);
    }
    private class ButtonListener implements ActionListener{
        @Override
        public void actionPerformed(ActionEvent e){
            String username = tUser.getText();
            String p = new String(tPassword.getPassword());

            /** Pentru AUTENTIFICARE verificam daca au fost introduse date, iar in caz negativ, mesaj
             * Gestionam conturile de utilizatori prin intermediul clasei Singleton ManagerUtilizatori si metoda getUtilizator() ce caută utilizatorul după email și parola
             * pentru autentificare si returneaza un utilizator, daca se autententifica cu succes sau null */

            if(e.getSource() == bLogin)
                if(managerUtilizatori.getUtilizator(username, p) != null)
                {
                    user.setUser(username, p); /// Daca exista si este gasit, salvăm credentialele utilizatorului

                    FereastraLogin.this.dispose();

                    f = new FereastraMeniu(username);
                    f.setSize(600, 350);//
                    f.setLocationRelativeTo(null);
                    f.setVisible(true);
                    f.setResizable(false);
                    f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                }
                else /// Daca utilizatorul incearca sa se conecteze cu date care nu se regasesc, afisam mesajul
                    JOptionPane.showMessageDialog(null, "Conectare eșuată! Date invalide!");

            /** Petru a crea un cont nou, folosind butonul INREGISTRARE, utilizatorul este obligat sa introduca un email si o parola, iar daca incearca sa se inregistreze fara a completa macar in una dintre
             cele doua TextField uri va aparea un mesaj informativ "Introduceti un email si o parola". Acest lucru se realizeaza in Ascultatorul butonului astfel: se creaza doua variabile ce primesc textul
             introdus in TextField si se verifica printr o conditie cu operatorul logic sau || */

            if(e.getSource() == bSignup)
                if (username.isEmpty() || p.isEmpty())
                    JOptionPane.showMessageDialog(null, "Introduceți un email și o parolă!");
                else
                    /** Verificam daca elementele introduse cu scopul unui inregistrari au fost deja folosite la o inregistrare anterioara
                     * Gestionam conturile de utilizatori prin intermediul clasei Singleton ManagerUtilizatori si metoda getUtilizator() ce caută utilizatorul după email și parola
                     * pentru autentificare si returneaza un utilizator, daca se autententifica cu succes sau null
                     * Daca nu retureaza null, adica a fost gasit un cont cu email ul si parola introduse, se afiseaza mesajul */

                    if (managerUtilizatori.getUtilizator(username, p) != null)
                        JOptionPane.showMessageDialog(null, "     Cont deja existent!");
                    else
                        {
                            /** Cream o variabila newUser prin metoda inregistreaza(user, parola) a clasei ManagerUtilizator
                             Daca utilizatorul a introdus un email sau o parola necorespunzatoare criteriilor de validare, vor aparea mesajele...
                             Se foloseste metoda esteValid(email) din clasa ValidatorEmail, respectiv estevalida(parola) din clasa ValidatorParola
                             Acesta este salvat in ArrayList-ul parametrizat dupa Utilizator, dar si in fisierul "conturiUtilizatori.txt" prin metoda salveaza(user) a clasei ManagerUtilizatori */

                            var newUser = managerUtilizatori.inregistreazaUtilizator(username, p);

                            if(newUser != null) {
                               /// Setam credentialele active prin instanta clasei CredentialeUtilizator si metoda setUser(user, parola) ce atribuie utilizatorului cele 2 atribute
                               user.setUser(username, p);

                              FereastraLogin.this.dispose();

                               f = new FereastraMesaj();
                               f.setSize(300, 100);
                               f.setLocationRelativeTo(null);
                               f.setResizable(false);
                               f.setVisible(true);
                            }
                        }
        }
    }
}
