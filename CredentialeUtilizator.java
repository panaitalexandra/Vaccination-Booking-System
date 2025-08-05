/**
 *
 * @author Panait Claudia-Alexandra
 */
public class CredentialeUtilizator {
    /** Variabilă statică pentru a păstra instanța unică a clasei Singleton,
     ce permite accesul la instanța fără a crea un obiect nou prin
     verificarea if(instanta == null) în metoda getInstance()

     Indeplineste criteriile Singleton
     Are constructorul privat, pentru a nu putea fi instanțiată din afara clasei
     Are o instanță statică privată a clasei în sine
     Oferă o metodă publică statică getInstance(), care returnează acea instanță unică */

    private static CredentialeUtilizator instanta;
    private String user, password;

    private CredentialeUtilizator() {}

    public void setUser(String user, String password){
        this.user = user;
        this.password = password;
    }
    public String getUser(){
        return user;
    }
    /// Mentinem datele de autentificare pentru toate ferestrele si controlul accesului asupra utilizatorului = resursa comuna
    public static CredentialeUtilizator getInstance(){
        if(instanta == null)
            instanta = new CredentialeUtilizator();
        return instanta;
    }
}
