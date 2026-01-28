# TaskManager – Android alkalmazás (Kotlin + Room)

Ez a projekt egy egyszerű, de modern megjelenésű **feladatkezelő Android alkalmazás**,  
amely Kotlin nyelven készült, **Room ORM** segítségével perzisztens adattárolással.

A feladat a KotlinShoppingList mintájára készült, a beadandó követelményeinek megfelelően.

---

## 📱 Funkciók

- Feladatok listázása
- Új feladat hozzáadása
- Feladat szerkesztése
- Feladat törlése (megerősítő dialógussal)
- Feladat kész / aktív állapot kezelése
- Szűrés: Összes / Aktív / Kész
- Dátum megjelenítése minden feladatnál
- Modern Material 3 megjelenés
- Üres lista állapot kezelése

---

## 🛠️ Technológiák

- Kotlin
- Jetpack Compose (Material 3)
- Room ORM (SQLite)
- Android Studio

---

## 🗄️ Adattárolás

Az alkalmazás Room ORM segítségével kezeli az adatokat:
- `Task` entity
- `TaskDao` DAO interfész
- `AppDatabase` Room adatbázis
- Repository + ViewModel architektúra

Az adatok az alkalmazás bezárása után is megmaradnak.

---

## ▶️ Futtatás

1. Projekt megnyitása Android Studio-ban
2. Gradle szinkronizálás
3. Emulator vagy fizikai eszköz indítása
4. Run ▶️

---

## 📄 Jegyzőkönyv

A jegyzőkönyv tartalmazza:
- Képernyőképeket az alkalmazás működéséről
- Forráskód részleteket
- Rövid magyarázatokat a funkciókhoz

A jegyzőkönyv a GitHub repóban is megtalálható.

---

### 📸 1. Főképernyő – feladatlista és szűrés
![Főképernyő](docs/images/fokepernyo.png)

**Funkciók:**
- Feladatok listázása
- Szűrés: Összes / Aktív / Kész
- Új feladat mező

**Kódrészlet (szűrés):**

private enum class Filter { ALL, ACTIVE, DONE }

var filter by remember { mutableStateOf(Filter.ALL) }

val filteredTasks = when (filter) {
    Filter.ALL -> tasks
    Filter.ACTIVE -> tasks.filter { !it.isDone }
    Filter.DONE -> tasks.filter { it.isDone }
}


### 📸 2. Feladat hozzáadása 
![Főképernyő](docs/images/feladat_hozzaadas.png)

**Funkciók:**

- Új feladat szövegének megadása

- Feladat mentése adatbázisba

**Kódrészlet (hozzáadás):**

OutlinedTextField(
value = newTaskTitle,
onValueChange = { newTaskTitle = it },
label = { Text("Új feladat") },
singleLine = true
)

Button(onClick = {
viewModel.insert(Task(title = newTaskTitle, description = ""))
newTaskTitle = ""
})


Magyarázat:
A felhasználó által megadott adat a ViewModelen keresztül kerül be a Room adatbázisba.

### 📸 3. Feladat megjelenítése dátummal
![Főképernyő](docs/images/feladat_kesz.png)

**Funkciók:**

- Feladat címének megjelenítése

- Létrehozás idejének megjelenítése

**Kódrészlet (dátum formázás):**

val dateText = remember(task.createdAt) {
SimpleDateFormat("yyyy.MM.dd HH:mm", Locale.getDefault())
.format(Date(task.createdAt))
}


Magyarázat:
A feladat létrehozásának ideje időbélyegként tárolódik, majd formázva jelenik meg.


### 📸 4. Feladat szerkesztese
![Főképernyő](docs/images/feladat_szerkesztese.png)

**Funkciók:**

- Feladat címének módosítása

- Feladat leírásának módosítása

**Kódrészlet (szerkesztés):**

AlertDialog(
title = { Text("Feladat szerkesztése") },
confirmButton = {
Button(onClick = {
viewModel.update(
task.copy(
title = editTitle,
description = editDescription
)
)
}) { Text("Mentés") }
}
)


Magyarázat:
A szerkesztés egy dialógusablakban történik, a módosított adat Room update művelettel kerül mentésre.


### 📸 5. Feladat törlése/megerősítés
![Főképernyő](docs/images/feladat_torles_megerosites.png)

**Funkciók:**

- Feladat törlése

- Megerősítő párbeszédablak

**Kódrészlet (törlés):**

AlertDialog(
title = { Text("Törlés") },
confirmButton = {
Button(onClick = {
viewModel.delete(task)
}) { Text("Törlés") }
}
)


Magyarázat:
A törlés előtt megerősítés szükséges, így elkerülhető a véletlen adatvesztés.


### 📸 6. Kész feladat megjelenítése
![Főképernyő](docs/images/hozzaadott_feladat_megjelenites.png)

**Funkciók:**

- Feladat készre jelölése

- Áthúzott megjelenítés

**Kódrészlet (kész állapot):**

Checkbox(
checked = task.isDone,
onCheckedChange = { viewModel.setDone(task, it) }
)

Text(
textDecoration = if (task.isDone)
TextDecoration.LineThrough
else TextDecoration.None
)


Magyarázat:
A kész feladat vizuálisan megkülönböztethető áthúzott szöveggel és halványabb színnel.


### 📸 7. Aktív feladatok szűrése
![Főképernyő](docs/images/feladat_aktiv.png)

**Funkciók:**

- Csak a nem kész feladatok megjelenítése

Magyarázat:
Az „Aktív” szűrő kizárja a már befejezett feladatokat a listából.


### 📸 8. Öres lista állapot
![Főképernyő](docs/images/fokepernyo.png)

**Funkciók:**

Visszajelzés, ha nincs feladat

**Kódrészlet (üres állapot):**

if (filteredTasks.isEmpty()) {
EmptyState(text = "Nincs feladat")
}


Magyarázat:
Ha nincs megjeleníthető adat, az alkalmazás informatív üzenetet jelenít meg.


## 👨‍💻 Némedy Tamás /N7NNR7/

Mobilprogramozás beadandó – Vizsgaidőszak  
