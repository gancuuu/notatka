

Klasa Grade.java To jest "pojemnik" na dane jednej oceny. Przechowuje wszystkie informacje o ocenie.

grades String wartość oceny np. "5" (pobrana ze Spinnera)

weight int waga oceny (1–11, ze SeekBar +1)

gradeType String typ: "Odp", "Spr" lub "Akt" (z RadioGroup)

czyDoSredniej boolean czy ocena wchodzi do obliczania średniej

public class Grade {
    private String grades;
    private int weight;
    private String gradeType;
    private boolean czyDoSredniej;

    // konstruktor – tworzy nową ocenę
    public Grade(String grades, int weight, String gradeType, boolean czyDoSredniej) { ... }

    // gettery – pozwalają odczytać pola z zewnątrz
    public String getGrades() { return grades; }
    public int getWeight()  { return weight; }
    public String getGradeType() { return gradeType; }
    public boolean isCzyDoSredniej() { return czyDoSredniej; }
}




____________________________________________________________



Klasa GradeAdapter.java Adapter listy
Adapter to "tłumacz" między listą danych (List<Grade>) a widokiem ListView na ekranie. Bez adaptera ListView nie wie jak wyświetlić obiekty.

public class GradeAdapter extends ArrayAdapter<Grade> {

    // konstruktor adaptera
    public GradeAdapter(Context context, List<Grade> grades) {
        super(context, 0, grades); // 0 = brak domyślnego layoutu
    }

    // wywoływane dla KAŻDEGO wiersza listy
    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        Grade grade = getItem(position); // pobierz ocenę na tej pozycji

        if (convertView == null) {  // jeśli wiersz jeszcze nie istnieje
            convertView = LayoutInflater.from(getContext())
                .inflate(android.R.layout.simple_list_item_1, parent, false);
        }

        TextView textView = convertView.findViewById(android.R.id.text1);
        String info = String.format(
            "Ocena: %s\nTyp: %s\nDo średniej: %s\nWaga: %d",
            grade.getGrades(), grade.getGradeType(),
            grade.isCzyDoSredniej() ? "Tak" : "Nie",
            grade.getWeight()
        );
        textView.setText(info);
        return convertView;
    }
}



_______________________________________________________________________


Metoda onCreate() uruchamia się przy starcie aplikacji. Tu "podpinasz" zmienne do elementów z layoutu XML.

Jak podpiąć element XML do zmiennej Java?
// 1. W XML nadaj element id, np. android:id="@+id/spinnerGrades"
// 2. W Java zadeklaruj zmienną:
private Spinner spinnerGrades;

// 3. W onCreate() podepnij przez:
spinnerGrades = findViewById(R.id.spinnerGrades); // id musi się zgadzać!

Wszystkie podpięcia w tej aplikacji:
spinnerGrades Spinner lista rozwijana z ocenami (1–6)

seekBarWeight SeekBar suwak do wyboru wagi (0–10, wyświetlana +1)

radioGroupType RadioGroup grupa przycisków – kategoria oceny

radioSpr/Akty/Odp RadioButton poszczególne opcje w RadioGroup

czyDoSredniej CheckBox checkbox – czy liczyć do średniej

dodaj Button przycisk "Dodaj ocenę"

listViewGrades ListView lista wyświetlanych ocen

tvSrednia TextView tekst wyświetlający obliczoną średnią

tvPromoPercent TextView tekst pokazujący aktualną wagę (obok suwaka)


_______________________________________________________________________


SeekBar – suwak wagi
seekBarWeight.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
    @Override
    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
        int weight = progress + 1; // SeekBar zaczyna od 0, waga od 1
        tvPromoPercent.setText(String.valueOf(weight));
    }
    // onStartTrackingTouch i onStopTrackingTouch muszą być, ale mogą być puste
});
Button – dodawanie oceny
dodaj.setOnClickListener(v -> {
    addGrade(); // deleguje logikę do osobnej metody
});
Podpięcie adaptera do ListView
gradeAdapter = new GradeAdapter(this, gradeList);
listViewGrades.setAdapter(gradeAdapter);




___________________________________________

Metoda addGrade() – jak dodaje się ocenę

1
Pobierz ocenę ze Spinnera:
String grade = spinnerGrades.getSelectedItem().toString();

2
Pobierz wagę z SeekBar (+1 bo zaczyna od 0):
int weight = seekBarWeight.getProgress() + 1;

3
Sprawdź który RadioButton jest zaznaczony:
int selectedRadioId = radioGroupType.getCheckedRadioButtonId();
Potem porównaj z R.id.radioSpr / radioAkty / radioOdp

4
Pobierz stan CheckBoxa:
boolean countToAverage = czyDoSredniej.isChecked();

5
Utwórz nowy obiekt Grade i dodaj do listy:
Grade newGrade = new Grade(grade, weight, gradeType, countToAverage);
gradeList.add(newGrade);

6
Odśwież ListView i przelicz średnią:
gradeAdapter.notifyDataSetChanged();
resetForm();
updateAverage();


____________________________________________________________________


Metoda updateAverage() – obliczanie średniej ważonej

private void updateAverage() {
    double weightedSum = 0;
    int totalWeight = 0;

    for (Grade grade : gradeList) {
        if (grade.isCzyDoSredniej()) {            // tylko te z zaznaczonym checkboxem
            double value = Double.parseDouble(grade.getGrades()); // String → double
            int weight = grade.getWeight();
            weightedSum += value * weight;       // suma (ocena × waga)
            totalWeight += weight;               // suma wszystkich wag
        }
    }

    if (totalWeight > 0) {
        double average = weightedSum / totalWeight;
        tvSrednia.setText(String.format("Średnia ocen: %.2f", average)); // 2 miejsca po przecinku
    } else {
        tvSrednia.setText("Średnia ocen: brak ocen");
    }
}



_____________________________________________________________________



Metoda resetForm() – czyszczenie formularza

spinnerGrades.setSelection(0);     // wróć do pierwszej pozycji
seekBarWeight.setProgress(0);     // suwak na minimum
radioGroupType.clearCheck();        // odznacz wszystkie radio
czyDoSredniej.setChecked(false);   // odznacz checkbox
tvPromoPercent.setText("1");      // wyświetl wagę 1


______________________________________________________________________


Layout XML – elementy i ich ID

spinnerGrades
Spinner
entries="@array/grades" – lista ocen z zasobu strings

seekBarWeight
SeekBar
max="10" progress="0" → zakres 0–10 (wyświetlane 1–11)

radioGroupType
RadioGroup
zawiera 3 RadioButtony – tylko jeden może być zaznaczony

cbSrednia
CheckBox
można zaznaczyć/odznaczyć niezależnie

btnDodaj
Button
uruchamia addGrade()

lvGrades
ListView
wyświetla listę ocen, potrzebuje adaptera

tvSrednia
TextView
pokazuje obliczoną średnią

tvPromoPercent
TextView
pokazuje aktualną wartość suwaka