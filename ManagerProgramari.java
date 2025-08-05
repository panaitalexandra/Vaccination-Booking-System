/**
 *
 * @author Panait Claudia-Alexandra
 */
import java.io.*;
import java.time.*;
import java.util.*;

public class ManagerProgramari {
    private List<Programare> programari;//O listă care reține toate programările actuale din memorie

    public ManagerProgramari() {
        programari = new ArrayList<>();//initializeaza lista cu o lista goala
        citesteDinFisier();//incarca  din fisier toate programarile salvate anterior
    }

    public boolean adaugaProgramare(Programare p) {//adauga o progrmare noua
        for (Programare prog : programari)//evita programarile duble
            if (prog.getBeneficiar().equals(p.getBeneficiar()) &&
                    prog.getData().equals(p.getData()) &&
                    prog.getOra().equals(p.getOra()))
                return false;

        programari.add(p);//adauga programarea  in lista
        scrieInFisier();//o scrie in fisier
        return true;//daca a adaugat-o cu succes
    }

    public boolean stergeProgramare(Beneficiar b) {
        boolean modificat = false;//presupun ca nu a modificat-o
        Iterator<Programare> it = programari.iterator();
        //sterg toate programarile beneficiarului meu
        while (it.hasNext()) {//cat timp exista urmatorul adica parcurge toata lista de  programarile
            Programare p = it.next();
            if (p.getBeneficiar().equals(b)) {//daca beneficiarul meu este egal cu beneficiarul pe care vreau sa il sterg
                it.remove();//il sterg
                modificat = true;//modific ca sa imi dau seama ca am sters programarea
            }
        }
        if (modificat)//daca s-a modificat lista se actualizeaza fisierul
            scrieInFisier();
        return modificat;
    }

    public List<Programare> getProgramariPentruBeneficiar(Beneficiar b) {//creeaza o lista cu toate programarile pt beneficiarul meu
        List<Programare> rez = new ArrayList<>();//initializeaza o noua lista pentru a pune programarile beneficarului meu
        for (Programare p : programari)
            if (p.getBeneficiar().equals(b))//parcurge toate programarile si verifica care sunt pt beneficarul meu
                rez.add(p);//le adauga in lista
        return rez;
    }

    private void citesteDinFisier() {
        File f = new File("programari.txt");//numele fisierului meu
        if (!f.exists()) return;//daca nu exista fisierul

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {//deschide fisierul pt citire
            String linie;
            while ((linie = br.readLine()) != null) {//citeste cat timp linia pe care sunt nu este null
                // Format: nume;prenume;cnp;data;ora;centru
                String[] parti = linie.split(";");//imparte linia folosind ca separator ;
                if (parti.length == 7) {
                    String nume = parti[0];
                    String prenume = parti[1];
                    String cnp = parti[2];
                    String centru = parti[3];
                    LocalDate data = LocalDate.parse(parti[4]);
                    LocalTime ora = LocalTime.parse(parti[5]);
                    String vaccin = parti[6];

                    Beneficiar b = new Beneficiar(nume, prenume, cnp, null);
                    Vaccin tipVaccin = new Vaccin(vaccin);
                    Programare p = new Programare(b, centru, data, ora, tipVaccin);
                    programari.add(p);//adauga programarea in lista
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void scrieInFisier() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter("programari.txt"))) {//deschide fisierul pt scriere
            for (Programare p : programari) {//parcurge toate programarile
                bw.write(p.toFileString());//scrie programarea apoi linie noua
                bw.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
