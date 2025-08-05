/**
 *
 * @author Panait Claudia-Alexandra
 */
import java.time.*;
/// Importăm clasa LocalDate și clasa Period din java.time pentru a lucra cu date calendaristice

public class Beneficiar {
    private int varsta;
    private Persoana p;

    ///relatie de asociere intre beneficiar - clasa proproetate ce detine referinta la o instanta a clasei Persoana
    private String dizabilitate;

    public Beneficiar(String nume, String prenume, String cnp, String dizabilitate){    /// Constructor care primește informațiile personale minime + dizabilitate
        p = new Persoana(nume, prenume, cnp); /// Inițializare obiect Persoana
        this.dizabilitate = dizabilitate != null ? dizabilitate : estePersoanaCuDizabilitati();  /// Dacă dizabilitatea este null, se apelează metoda
        this.varsta = calculeazaVarsta(cnp);
    }
    /// Constructor suprascris pentru a include și datele din cartea de identitate
    public Beneficiar(String nume, String prenume, String cnp, String serie, String numar, String judet, String localitate, String dizabilitate) {
        this.p = new Persoana(nume, prenume, cnp, serie, numar, judet, localitate);
        this.varsta = calculeazaVarsta(cnp);
        this.dizabilitate = dizabilitate != null ? dizabilitate : estePersoanaCuDizabilitati();
    }
    public Persoana getPersoana(){
        p.setCarteIdentitate(p.getCarteIdentitate());
        return p;
    }

    int calculeazaVarsta(String cnp) {
        if(cnp == null || cnp.length() != 13){ /// Verificăm dacă CNP are lungimea corectă
            System.out.println("CNP invalid");
            return -1;
        }
        try {
            char sex = cnp.charAt(0);
            int an = Integer.parseInt(cnp.substring(1, 3));
            int luna = Integer.parseInt(cnp.substring(3, 5));
            int zi = Integer.parseInt(cnp.substring(5, 7));

            int anNastere = switch (sex) {
                case '1', '2' -> 1900 + an;
                case '5', '6' -> 2000 + an;
                default -> throw new IllegalArgumentException("CNP invalid");
            };
            LocalDate dataNastere = LocalDate.of(anNastere, luna, zi);
            /// Cream data nașterii și calculam vârsta comparând cu data curentă
            return Period.between(dataNastere, LocalDate.now()).getYears();
        }catch (IllegalArgumentException e) {
            System.out.println("Eroare" + e.getMessage()); /// Dacă apare o eroare la extragerea datelor, se prinde excepția
            return -1;
        }
    }

    public String getCategoriaRisc() {
        if (varsta >= 65)
            return "Categoria a II-a A";
        return "Fără risc major";
    }
    public String estePersoanaCuDizabilitati() {
        return dizabilitate;
    }
    public int getVarsta() {
        return varsta;
    }
    @Override
    public String toString() {
        return p.getNume() + " " + p.getPrenume() + ", CNP: " + p.getCNP() + ", varsta: " + varsta + ", risc: " + dizabilitate;
    }
    @Override
    public boolean equals(Object o) {    /// Compararea a două obiecte Beneficiar pe baza CNP-ului
        if (this == o) return true;

        ///Verifică dacă obiectul primit este null sau nu este din aceeași clasă (Beneficiar).
        if (o == null || getClass() != o.getClass()) return false;

        ///Dupa ce obiectul o a trecut de verificarile anterioare, deci este din clasa Beneficiar
        ///Folosim un cast din Object in Beneficiar pt accesare atributelor
        Beneficiar that = (Beneficiar) o;

        return p.getCNP().equals(that.p.getCNP());
    }
}