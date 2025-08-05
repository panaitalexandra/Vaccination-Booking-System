import java.awt.*;
import javax.swing.*;
import java.awt.event.*;
/**
 * /Fereastră intermediară care informează utilizatorul că trebuie să își completeze profilul
 *  Apare după crearea unui cont nou cu succes
 *
 * @author Panait Claudia-Alexandra
 */

public class FereastraMesaj extends JFrame {
    private JButton bCompleteaza;
    private JLabel lMesaj;
    private CredentialeUtilizator user = CredentialeUtilizator.getInstance(); /// singleton cu credentialele active
    /// user devine un obiect global care păstrează datele de login în toată aplicația

    public FereastraMesaj() {
        super("Informare");
        lMesaj = new JLabel("     Continua prin completarea profilului!");
        bCompleteaza = new JButton("Completeaza profilul");

        /// Panou pentru mesaj
        var pContent = new JPanel();
        pContent.add(lMesaj);
        this.add(pContent, BorderLayout.CENTER);

        /// Panou pentru buton
        var pButton = new JPanel();
        pButton.add(bCompleteaza);
        this.add(pButton, BorderLayout.SOUTH);

        /// Ascultător atașat butonului printr-o funcție lambda
        bCompleteaza.addActionListener(e -> {
                FereastraMesaj.this.dispose();

                /// Creează instanța ferestrei de meniu, folosind utilizatorul conectat
                FereastraMeniu fMeniu = new FereastraMeniu(user.getUser());
                fMeniu.setVisible(false); /// dar nu o afișează încă
                fMeniu.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

                /// Deschide fereastra pentru completarea profilului,
                /// transmițând ca parametru fereastra de meniu pentru actualizări ulterioare
                FereastraProfil fProfil = new FereastraProfil(fMeniu);
                fProfil.setSize(500, 400);
                fProfil.setLocationRelativeTo(null);
                fProfil.setResizable(false);
                fProfil.setVisible(true);
            });
    }
}