# BombaMod (1.21.4, Fabric) - wersja kosmetyczna/lokalna

## Co robi
- `/bomba <nick>` – uruchamia u Ciebie (i tylko u Ciebie) licznik "BOMBA 60..0"
  wyświetlany nad głową wskazanego gracza.
- Domyślnie po 15 sekundach (można podać inną liczbę: `/bomba <nick> <sekundy>`,
  1-60) dany gracz **u Ciebie lokalnie przestaje być renderowany** - znika z
  Twojego ekranu. Na serwerze nic się nie zmienia: gracz nadal gra, inni go
  widzą normalnie, nie jest kickowany ani w żaden sposób ograniczany.
- `/odbomba <nick>` – przywraca Ci jego normalną widoczność.

To wyłącznie efekt kliencki (lokalne ukrywanie renderu + własny tekst w
świecie). Mod nie wysyła żadnych pakietów do serwera związanych z tą funkcją
i nie wpływa na rozgrywkę innych graczy.

## Ustawienia wyglądu (GUI)
Naciśnij klawisz **B** (domyślny, można zmienić w Ustawienia -> Sterowanie ->
kategoria "BombaMod"), żeby otworzyć okienko, w którym zmienisz kolor i
pogrubienie napisu "BOMBA 60..0" nad głową gracza. Ustawienia zapisują się do
`config/bombamod.properties` i przetrwają restart gry.

Uwaga: domyślnie NIE jest to klawisz Q, bo Q w zwykłym Minecrafcie służy do
wyrzucania przedmiotu z ręki - przypięcie tam czegoś innego powodowałoby, że
oba działania odpalałyby się razem. Jeśli mimo to chcesz Q, możesz to zmienić
w Sterowaniu, ale miej świadomość tego konfliktu.

## Budowanie
Wymagany Java 21 oraz dostęp do internetu (Gradle pobierze Minecrafta, Yarn,
Fabric Loader i Fabric API).

```bash
./gradlew build
```

Gotowy plik: `build/libs/bombamod-1.0.0.jar`.

Wrzuć go do folderu `mods/` obok zainstalowanego Fabric Loadera i Fabric API
(dokładnie w wersji dla Minecraft 1.21.4).

## Jeśli build się nie powiedzie na mixinie
Yarn mappings bywają aktualizowane między buildami. Jeśli
`EntityRenderDispatcherMixin` nie skompiluje się (błąd "cannot find method
render..."), otwórz zdekompilowane źródła `EntityRenderDispatcher` (np. przez
Linkie / mapping viewer dla swojej wersji Yarn) i dopasuj deskryptor metody w
adnotacji `@Inject(method = "...")` do aktualnej sygnatury metody `render`,
która jako pierwszy argument przyjmuje `Entity`.

## Pliki projektu
- `gradle.properties`, `build.gradle`, `settings.gradle` – konfiguracja Fabric Loom
- `src/main/resources/fabric.mod.json` – metadane moda (mod czysto kliencki)
- `src/main/java/com/bombamod/BombaManager.java` – stan graczy / liczniki
- `src/main/java/com/bombamod/BombaRenderer.java` – rysowanie licznika nad głową
- `src/main/java/com/bombamod/BombaModClient.java` – rejestracja komend `/bomba`, `/odbomba`
- `src/main/java/com/bombamod/mixin/EntityRenderDispatcherMixin.java` – lokalne ukrywanie renderu gracza
