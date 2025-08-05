import java.util.Random;
/**
 *
 * @author Panait Claudia-Alexandra
 */
public class Vaccin {
    private String nume;
    private int zilePanaLaRapel;

    public Vaccin(String nume) {
        this.nume = nume;
        this.zilePanaLaRapel = calculeazaZileRapel(nume);
    }
    public static Vaccin alegeVaccin() {
        String[] vaccinuri = {"Pfizer", "Moderna", "AstraZeneca"};
        int index = new Random().nextInt(vaccinuri.length);//alege un indexul random din lista de vacine
        return new Vaccin(vaccinuri[index]);//returneaza vaccinul cu indexul generat
    }
    private int calculeazaZileRapel(String nume) {
        return switch (nume.toLowerCase()) {//numele vaccinului cu litere mici
            case "astrazeneca" -> 56;//pt fiecare vaccin
            case "pfizer" -> 21;
            case "moderna" -> 28;
            default -> 0;
        };
    }
    public String getNume() {
        return nume;
    }

    public int getZilePanaLaRapel() {
        return zilePanaLaRapel;
    }

    @Override
    public String toString() {
        return nume;
    }

}
