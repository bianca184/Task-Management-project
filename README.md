# PT2025_30222_Iacob_Bianca_Assignment_1



Această aplicație oferă o soluție de gestionare a angajaților și a sarcinilor atribuite acestora, având o interfață grafică dezvoltată cu Java Swing. Sistemul permite definirea de sarcini simple sau complexe (care pot conține sub-sarcini), urmărirea progresului acestora și asocierea lor cu angajați. Persistența datelor este realizată prin serializare, astfel încât informațiile introduse sunt salvate și încărcate automat la rulări ulterioare ale aplicației.


Funcționalități principale
-Adăugarea de angajați în sistem
-Crearea de sarcini simple (cu oră de început și sfârșit)
-Crearea de sarcini complexe care pot conține recursiv alte sarcini (simple sau complexe)
-Atribuirea sarcinilor către angajați
-Modificarea statusului unei sarcini atribuite
-Vizualizarea listei de angajați, sarcini și relația dintre acestea
-Afișarea de statistici privind progresul sarcinilor pentru fiecare angajat
-Structura aplicației model

Conține clasele de bază:

Employee: reprezintă un angajat, identificat printr-un ID și un nume.
Task (abstract): clasa de bază pentru sarcini, conține ID și status.
SimpleTask: extinde Task, include oră de început și sfârșit și permite calculul duratei.
ComplexTask: extinde Task, conține o listă de sub-sarcini și poate calcula durata totală cumulată.
access
DataPersistence: clasa responsabilă de salvarea și încărcarea datelor folosind serializare (fișiere .txt binare).
logic
TaskManagement: clasa care gestionează logica aplicației, inclusiv relația dintre angajați și sarcini, precum și operații precum adăugare, atribuire, modificare status și calculul statisticilor.
gui
View: interfața grafică principală, care oferă acces la toate funcționalitățile prin butoane și ferestre de dialog.
TaskManagerWindow: fereastră dedicată gestionării ierarhiei sarcinilor complexe, permițând navigarea și adăugarea recursivă de subtasks.

Persistența datelor

La fiecare modificare (adăugare de angajat, sarcină, atribuire, modificare status), datele sunt salvate automat în fișiere:
employees.txt – lista angajaților
tasks.txt – lista sarcinilor
task_map.txt – maparea dintre angajați și sarcini
La pornirea aplicației, aceste fișiere sunt încărcate automat.