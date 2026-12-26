package com.terraduo.companion;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** Companion UI strings. The game supplies its own localized item names and tooltips. */
final class Strings {
    private static final Map<String, String[]> TABLE = new HashMap<>();
    private static Language language = Language.ENGLISH;

    // Older Android build tools cannot read the unnamed enum parameters emitted by newer javac versions.
    static final class Language {
        private static final Language ENGLISH = new Language(0, "en", "English");
        private static final Language RUSSIAN = new Language(1, "ru", "Русский");
        private static final Language SPANISH = new Language(2, "es", "Español");
        private static final Language POLISH = new Language(3, "pl", "Polski");
        private static final Language[] SUPPORTED = {ENGLISH, RUSSIAN, SPANISH, POLISH};

        private final int column;
        final String code;
        final String label;

        private Language(int column, String code, String label) {
            this.column = column;
            this.code = code;
            this.label = label;
        }

        static Language[] values() {
            return SUPPORTED.clone();
        }

        static Language fromCulture(String culture) {
            if (culture == null) return ENGLISH;
            switch (Locale.forLanguageTag(culture.replace('_', '-')).getLanguage()) {
                case "ru": return RUSSIAN;
                case "es": return SPANISH;
                case "pl": return POLISH;
                default: return ENGLISH;
            }
        }
    }

    static {
        put("inventory", "Inventory", "Инвентарь", "Inventario", "Ekwipunek");
        put("equipment", "Equipment", "Снаряжение", "Equipo", "Wyposażenie");
        put("craft", "Craft", "Крафт", "Fabricación", "Wytwarzanie");
        put("map", "Map", "Карта", "Mapa", "Mapa");
        put("people", "People", "Люди", "Gente", "Ludzie");
        put("chat_title", "Chat", "Чат", "Chat", "Czat");
        put("emotes", "Emotes", "Эмоции", "Emotes", "Emotki");
        put("chat_send", "Send", "Отправить", "Enviar", "Wyślij");
        put("chat_empty", "No messages yet", "Сообщений пока нет", "Aún no hay mensajes", "Brak wiadomości");
        put("chat_hint", "Type a message or a /command", "Введи сообщение или /команду", "Escribe un mensaje o un /comando", "Wpisz wiadomość lub /komendę");
        put("nearby", "Nearby", "Рядом", "Cerca", "W pobliżu");
        put("talk", "Talk", "Поговорить", "Hablar", "Rozmawiaj");
        put("trades_here", "trades", "торгует", "comercia", "handluje");
        put("tiles", "tiles", "кл.", "casillas", "pól");
        put("quick_stack", "Stack to chests", "В сундуки рядом", "Apilar en cofres", "Do skrzyń obok");
        put("filter_0", "All", "Все", "Todo", "Wszystko");
        put("filter_1", "Weapons", "Оружие", "Armas", "Broń");
        put("filter_2", "Tools", "Инструменты", "Herramientas", "Narzędzia");
        put("filter_3", "Armor", "Броня", "Armadura", "Zbroja");
        put("filter_4", "Potions", "Зелья", "Pociones", "Mikstury");
        put("filter_5", "Blocks", "Блоки", "Bloques", "Bloki");
        put("ctab_0", "Recipes", "Рецепты", "Recetas", "Przepisy");
        put("ctab_1", "Banners", "Баннеры", "Estandartes", "Sztandary");
        put("ctab_2", "Guide", "Гид", "Guía", "Przewodnik");
        put("banners_empty", "No banners to claim yet. Every 50 kills of an enemy earn its banner.",
            "Пока нет баннеров. За каждые 50 убийств врага даётся его баннер.",
            "Aún no hay estandartes. Cada 50 muertes de un enemigo dan su estandarte.",
            "Brak sztandarów. Każde 50 zabójstw wroga daje jego sztandar.");
        put("banner_all", "Claim all", "Забрать все", "Reclamar todo", "Odbierz wszystkie");
        put("banner_claimed", "claimed", "получен", "reclamado", "odebrano");
        put("guide_hint", "Tap an item to see every recipe that makes it or uses it.",
            "Нажми предмет, чтобы увидеть все рецепты, где он создаётся или используется.",
            "Toca un objeto para ver todas las recetas que lo crean o lo usan.",
            "Dotknij przedmiotu, aby zobaczyć wszystkie przepisy, w których występuje.");
        put("guide_talking", "The Guide is listening: pick an item.", "Гид слушает: выбери предмет.",
            "La Guía te escucha: elige un objeto.", "Przewodnik słucha: wybierz przedmiot.");
        put("rv_makes", "Makes it", "Создаёт", "Lo crea", "Tworzy");
        put("rv_uses", "Uses it", "Использует", "Lo usa", "Używa");
        put("rv_none", "No recipes", "Рецептов нет", "Sin recetas", "Brak przepisów");
        put("recipes_btn", "Recipes", "Рецепты", "Recetas", "Przepisy");
        put("house_check", "Check room", "Проверить", "Revisar", "Sprawdź");
        put("house_move", "Move in", "Заселить", "Mudar", "Wprowadź");
        put("house_not_enclosed", "Not a closed room here", "Здесь нет замкнутой комнаты", "Aquí no hay habitación cerrada", "Tu nie ma zamkniętego pokoju");
        put("house_missing", "Room is closed but lacks", "Комната замкнута, но нет", "La habitación está cerrada pero falta", "Pokój jest zamknięty, ale brak");
        put("house_unsuitable", "Room does not meet the needs", "Комната не подходит", "La habitación no cumple los requisitos", "Pokój nie spełnia wymagań");
        put("house_ok", "Room is suitable", "Комната подходит", "La habitación es adecuada", "Pokój nadaje się");
        put("house_light", "a light", "света", "luz", "światła");
        put("house_door", "a door", "двери", "puerta", "drzwi");
        put("house_chair", "a chair", "стула", "silla", "krzesła");
        put("house_table", "a table", "стола", "mesa", "stołu");
        put("house_moved", "moved in", "заселён", "se mudó", "wprowadzony");
        put("house_failed", "cannot move in here", "сюда нельзя заселить", "no puede mudarse aquí", "nie może się tu wprowadzić");
        put("team", "Team", "Команда", "Equipo", "Drużyna");
        put("team_0", "None", "Нет", "Ninguno", "Brak");
        put("team_1", "Red", "Красная", "Rojo", "Czerwona");
        put("team_2", "Green", "Зелёная", "Verde", "Zielona");
        put("team_3", "Blue", "Синяя", "Azul", "Niebieska");
        put("team_4", "Yellow", "Жёлтая", "Amarillo", "Żółta");
        put("team_5", "Pink", "Розовая", "Rosa", "Różowa");
        put("on", "on", "вкл", "sí", "wł.");
        put("off", "off", "выкл", "no", "wył.");
        put("npcs_town", "Town NPCs", "Жители", "Habitantes", "Mieszkańcy");
        put("homeless", "Homeless", "Без дома", "Sin hogar", "Bezdomny");
        put("has_home", "Has a home", "Есть дом", "Tiene hogar", "Ma dom");
        put("players_list", "Players", "Игроки", "Jugadores", "Gracze");
        put("no_players", "No other players", "Других игроков нет", "No hay otros jugadores", "Brak innych graczy");
        put("armor_total", "Defense", "Броня", "Defensa", "Obrona");
        put("loadout", "Armor set", "Набор брони", "Conjunto", "Zestaw");
        put("hp", "Life", "Жизнь", "Vida", "Życie");
        put("mana", "Mana", "Мана", "Maná", "Mana");
        put("hide_hud", "Hide HUD", "Скрыть HUD", "Ocultar HUD", "Ukryj HUD");
        put("show_hud", "Show HUD", "Вернуть HUD", "Mostrar HUD", "Pokaż HUD");
        put("open_world", "Open a single-player world through TL Pro", "Открой одиночный мир через TL Pro", "Abre un mundo de un jugador desde TL Pro", "Otwórz świat dla jednego gracza przez TL Pro");
        put("pick_target", "choose a destination slot", "выбери слот назначения", "elige una ranura de destino", "wybierz pole docelowe");
        put("pet_shown", "Pet: on", "Питомец: вкл", "Mascota: sí", "Zwierzak: wł.");
        put("pet_hidden", "Pet: off", "Питомец: выкл", "Mascota: no", "Zwierzak: wył.");
        put("light_shown", "Light: on", "Свет: вкл", "Luz: sí", "Światło: wł.");
        put("light_hidden", "Light: off", "Свет: выкл", "Luz: no", "Światło: wył.");
        put("wings_shown", "Wings: on", "Крылья: вкл", "Alas: sí", "Skrzydła: wł.");
        put("wings_hidden", "Wings: off", "Крылья: выкл", "Alas: no", "Skrzydła: wył.");
        put("bestiary", "Bestiary", "Бестиарий", "Bestiario", "Bestiariusz");
        put("people_tab", "Team and town", "Команда и город", "Equipo y pueblo", "Drużyna i miasto");
        put("bf_0", "All", "Все", "Todos", "Wszystkie");
        put("bf_1", "Enemies", "Враги", "Enemigos", "Wrogowie");
        put("bf_2", "Bosses", "Боссы", "Jefes", "Bossowie");
        put("bf_3", "Critters", "Зверьки", "Bichos", "Zwierzątka");
        put("bf_4", "Town", "Жители", "Aldeanos", "Mieszkańcy");
        put("bestiary_found", "Found", "Найдено", "Encontrado", "Znaleziono");
        put("bestiary_kills", "Kills", "Убито", "Derrotas", "Pokonani");
        put("bestiary_unknown", "Not met yet", "Ещё не встречен", "Aún sin conocer", "Jeszcze nie spotkany");
        put("bestiary_loading", "Loading...", "Загрузка...", "Cargando...", "Ładowanie...");
        put("map_unexplored", "Not explored yet", "Ещё не исследовано", "Sin explorar", "Jeszcze nie odkryte");
        put("map_unknown_block", "Nothing here", "Здесь пусто", "Nada aquí", "Tu nic nie ma");
        put("pause", "Pause", "Пауза", "Pausa", "Pauza");
        put("st_life", "Health", "Здоровье", "Vida", "Zdrowie");
        put("st_damage", "Damage", "Урон", "Daño", "Obrażenia");
        put("st_defense", "Defense", "Защита", "Defensa", "Obrona");
        put("st_kb", "Knockback resist", "Сопр. отбрасыванию", "Res. empuje", "Odporność na odrzut");
        put("st_value", "Value", "Цена", "Valor", "Wartość");
        put("bst_found_in", "Found in", "Где встречается", "Se encuentra en", "Występuje w");
        put("bst_drops", "Drops", "Добыча", "Botín", "Łupy");
        put("bst_locked_stats", "Defeat it more times to learn its stats", "Победи ещё раз, чтобы узнать параметры", "Derrótalo más para ver sus datos", "Pokonaj więcej razy, by poznać dane");
        put("bst_locked_drops", "Defeat it more times to see its drops", "Победи ещё раз, чтобы увидеть добычу", "Derrótalo más para ver su botín", "Pokonaj więcej razy, by zobaczyć łupy");
        put("bst_no_text", "Nothing is known about it yet", "О нём пока ничего не известно", "Aún no se sabe nada", "Nic o tym jeszcze nie wiadomo");
        put("bf_found", "Found", "Открытые", "Hallados", "Znalezione");
        put("bst_habitat", "Habitat", "Среда обитания", "Hábitat", "Środowisko");
        put("bst_any", "Any", "Любая", "Cualquiera", "Dowolne");
        put("info_title", "Info accessories", "Информационные аксессуары", "Accesorios de información", "Akcesoria informacyjne");
        put("bst_empty", "Nothing here yet", "Здесь пока пусто", "Nada por ahora", "Na razie pusto");
        put("mod_stale", "The mod in the game is outdated: import the new mod pack in TL Pro and restart the game", "Мод в игре устарел: импортируй новый мод в TL Pro и перезапусти игру", "El mod del juego está desactualizado: importa el nuevo en TL Pro y reinicia el juego", "Mod w grze jest nieaktualny: zaimportuj nowy w TL Pro i uruchom grę ponownie");
        put("command_lost", "The command may not have reached the game - check it and try again", "Команда могла не дойти до игры: проверь и повтори", "Puede que el comando no llegara al juego: compruébalo y repite", "Polecenie mogło nie dotrzeć do gry: sprawdź i spróbuj ponownie");
        put("sprites_missing", "No game sprites on this device: run Install.bat (or tools/install.py) on the PC", "На устройстве нет спрайтов игры: запусти Install.bat (или tools/install.py) на ПК", "No hay sprites del juego en el dispositivo: ejecuta Install.bat (o tools/install.py) en el PC", "Brak sprite'ów gry na urządzeniu: uruchom Install.bat (lub tools/install.py) na komputerze");
        put("diag_line", "App %1$s  ·  mod protocol %2$s  ·  sprite pages %3$s", "Приложение %1$s  ·  протокол мода %2$s  ·  страниц спрайтов %3$s", "App %1$s  ·  protocolo del mod %2$s  ·  páginas de sprites %3$s", "Aplikacja %1$s  ·  protokół moda %2$s  ·  stron sprite'ów %3$s");
        put("search", "Search", "Поиск", "Buscar", "Szukaj");
        put("search_hint", "Item name", "Название предмета", "Nombre del objeto", "Nazwa przedmiotu");
        put("search_done", "Done", "Готово", "Hecho", "Gotowe");
        put("search_clear", "Clear", "Сбросить", "Borrar", "Wyczyść");
        put("talk_kind_close", "Close", "Закрыть", "Cerrar", "Zamknij");
        put("setup_title", "Terraduo setup", "Настройка Terraduo", "Configuración de Terraduo", "Konfiguracja Terraduo");
        put("setup_intro", "Everything is prepared on this device, no PC needed. Terraria (Google Play) and TL Pro must be installed.", "Всё готовится на этом устройстве, ПК не нужен. Нужны Terraria (Google Play) и TL Pro.", "Todo se prepara en este dispositivo, sin PC. Hacen falta Terraria (Google Play) y TL Pro.", "Wszystko przygotowuje się na tym urządzeniu, komputer nie jest potrzebny. Potrzebne są Terraria (Google Play) i TL Pro.");
        put("st_terraria", "1. Terraria", "1. Terraria", "1. Terraria", "1. Terraria");
        put("st_tlpro", "2. TL Pro", "2. TL Pro", "2. TL Pro", "2. TL Pro");
        put("st_sprites", "3. Game sprites", "3. Спрайты игры", "3. Sprites del juego", "3. Sprite'y gry");
        put("st_mod", "4. Mod for TL Pro", "4. Мод для TL Pro", "4. Mod para TL Pro", "4. Mod dla TL Pro");
        put("st_start", "5. Start", "5. Запуск", "5. Inicio", "5. Start");
        put("inst_ver", "Installed (version %s)", "Установлена (версия %s)", "Instalada (versión %s)", "Zainstalowana (wersja %s)");
        put("inst_not", "Not installed", "Не установлена", "No instalada", "Niezainstalowana");
        put("get_play", "Get on Google Play", "Открыть в Google Play", "Abrir en Google Play", "Otwórz w Google Play");
        put("game_unreadable", "Installed, but its data could not be read", "Установлена, но данные игры не читаются", "Instalada, pero no se pueden leer sus datos", "Zainstalowana, ale nie można odczytać jej danych");
        put("sprites_none", "Not prepared yet", "Ещё не подготовлены", "Aún sin preparar", "Jeszcze nie przygotowane");
        put("sprites_ready", "Ready: %d pages", "Готово: %d страниц", "Listo: %d páginas", "Gotowe: %d stron");
        put("sprites_old", "Need to be prepared again (the app or the game was updated)", "Нужно подготовить заново (обновилось приложение или игра)", "Hay que prepararlos de nuevo (se actualizó la app o el juego)", "Trzeba przygotować ponownie (zaktualizowano aplikację lub grę)");
        put("sprites_btn", "Prepare sprites", "Подготовить спрайты", "Preparar sprites", "Przygotuj sprite'y");
        put("sprites_redo", "Prepare again", "Подготовить заново", "Preparar de nuevo", "Przygotuj ponownie");
        put("sprites_note", "Decoded from your own copy of Terraria on this device; nothing leaves it. Takes about a minute.", "Расшифровываются из вашей копии Terraria на этом устройстве, ничего не отправляется. Около минуты.", "Se decodifican desde tu propia copia de Terraria en este dispositivo; nada sale de él. Tarda un minuto.", "Dekodowane z Twojej kopii Terrarii na tym urządzeniu, nic go nie opuszcza. Zajmuje około minuty.");
        put("sprites_working", "Working, keep the screen on...", "Идёт работа, не гасите экран...", "Trabajando, deja la pantalla encendida...", "Trwa praca, nie gaś ekranu...");
        put("sprites_failed", "Failed: %s", "Ошибка: %s", "Error: %s", "Błąd: %s");
        put("cancel", "Cancel", "Отмена", "Cancelar", "Anuluj");
        put("mod_in_app", "Mod pack in this app: version %s", "Пакет мода в приложении: версия %s", "Paquete del mod en la app: versión %s", "Pakiet moda w aplikacji: wersja %s");
        put("mod_sent", "Last sent to TL Pro: version %s", "Последний раз передан в TL Pro: версия %s", "Último enviado a TL Pro: versión %s", "Ostatnio przekazany do TL Pro: wersja %s");
        put("mod_never", "Not sent to TL Pro yet", "В TL Pro ещё не передавался", "Aún no enviado a TL Pro", "Jeszcze nie przekazany do TL Pro");
        put("mod_running", "Running in the game (protocol %d)", "Работает в игре (протокол %d)", "Funcionando en el juego (protocolo %d)", "Działa w grze (protokół %d)");
        put("mod_waiting", "Not detected: start Terraria from TL Pro and open a single-player world", "Не обнаружен: запустите Terraria через TL Pro и откройте одиночный мир", "No detectado: inicia Terraria desde TL Pro y abre un mundo de un jugador", "Nie wykryto: uruchom Terrarię z TL Pro i otwórz świat jednoosobowy");
        put("mod_old", "The mod in the game is older (protocol %d): send the new pack and restart the game", "Мод в игре старее (протокол %d): передайте новый пакет и перезапустите игру", "El mod del juego es más antiguo (protocolo %d): envía el paquete nuevo y reinicia el juego", "Mod w grze jest starszy (protokół %d): przekaż nowy pakiet i uruchom grę ponownie");
        put("mod_btn", "Send the mod to TL Pro", "Передать мод в TL Pro", "Enviar el mod a TL Pro", "Przekaż mod do TL Pro");
        put("mod_help", "TL Pro opens its import: confirm it, enable the pack \"Terraduo Companion\" for your single-player profile, then start Terraria from TL Pro (restart it after every mod update).", "TL Pro откроет импорт: подтвердите, включите пакет «Terraduo Companion» для своего одиночного профиля и запустите Terraria через TL Pro (после каждого обновления мода — заново).", "TL Pro abre su importación: confírmala, activa el paquete «Terraduo Companion» para tu perfil de un jugador e inicia Terraria desde TL Pro (reiníciala tras cada actualización del mod).", "TL Pro otworzy import: potwierdź, włącz pakiet „Terraduo Companion” dla swojego profilu jednoosobowego i uruchom Terrarię z TL Pro (po każdej aktualizacji moda ponownie).");
        put("mod_saved", "TL Pro did not take the file. It was saved to Downloads: import it from there inside TL Pro.", "TL Pro не принял файл. Он сохранён в Загрузки: импортируйте его оттуда внутри TL Pro.", "TL Pro no aceptó el archivo. Se guardó en Descargas: impórtalo desde ahí dentro de TL Pro.", "TL Pro nie przyjął pliku. Zapisano go w Pobranych: zaimportuj go stamtąd w TL Pro.");
        put("open_tlpro", "Open TL Pro", "Открыть TL Pro", "Abrir TL Pro", "Otwórz TL Pro");
        put("start_btn", "Open the companion", "Открыть компаньон", "Abrir el compañero", "Otwórz towarzysza");
        put("start_note", "It opens on the bottom screen. Start Terraria from TL Pro first.", "Он откроется на нижнем экране. Сначала запустите Terraria через TL Pro.", "Se abre en la pantalla inferior. Primero inicia Terraria desde TL Pro.", "Otworzy się na dolnym ekranie. Najpierw uruchom Terrarię z TL Pro.");
        put("start_need", "Prepare the sprites first", "Сначала подготовьте спрайты", "Primero prepara los sprites", "Najpierw przygotuj sprite'y");
        put("setup_btn", "Setup", "Настройка", "Configuración", "Konfiguracja");
        put("buff_removed", "Removed", "Снято", "Quitado", "Usunięto");
        put("buff_debuff", "A debuff can't be removed", "Дебафф нельзя снять", "Un perjuicio no se puede quitar", "Debuffa nie można zdjąć");
        put("hint_drag", "Drag an item to move it", "Перетащи предмет, чтобы переместить", "Arrastra un objeto para moverlo", "Przeciągnij przedmiot, aby go przenieść");
        put("coins_ammo", "Coins and ammo", "Монеты и боеприпасы", "Monedas y munición", "Monety i amunicja");
        put("armor", "Armor and accessories", "Броня и аксессуары", "Armadura y accesorios", "Pancerz i akcesoria");
        put("vanity", "Vanity", "Внешний вид", "Apariencia", "Wygląd");
        put("dyes", "Dyes", "Красители", "Tintes", "Barwniki");
        put("pets", "Pets and mounts", "Питомцы и транспорт", "Mascotas y monturas", "Zwierzaki i wierzchowce");
        put("pet_dyes", "Pet and mount dyes", "Красители питомцев и транспорта", "Tintes de mascotas y monturas", "Barwniki zwierzaków i wierzchowców");
        put("locked", "Locked", "Закрыт", "Bloqueado", "Zablokowane");
        put("empty", "Empty", "Пусто", "Vacío", "Puste");
        put("no_recipes", "No recipes available", "Нет доступных рецептов", "No hay recetas disponibles", "Brak dostępnych receptur");
        put("page", "Page", "Страница", "Página", "Strona");
        put("craft_one", "Craft", "Создать", "Fabricar", "Wytwórz");
        put("map_loading", "Map is loading", "Карта загружается", "Cargando mapa", "Wczytywanie mapy");
        put("to_player", "To player", "К игроку", "Al jugador", "Do gracza");
        put("head", "Helmet", "Шлем", "Casco", "Hełm");
        put("body", "Chestplate", "Нагрудник", "Peto", "Napierśnik");
        put("legs", "Leggings", "Поножи", "Grebas", "Nagolenniki");
        put("accessory", "Accessory", "Аксессуар", "Accesorio", "Akcesorium");
        put("pet", "Pet", "Питомец", "Mascota", "Zwierzak");
        put("light", "Light", "Свет", "Luz", "Światło");
        put("minecart", "Minecart", "Вагонетка", "Vagoneta", "Wagonik");
        put("mount", "Mount", "Ездовое", "Montura", "Wierzchowiec");
        put("hook", "Hook", "Крюк", "Gancho", "Hak");
        put("day", "Day", "День", "Día", "Dzień");
        put("night", "Night", "Ночь", "Noche", "Noc");
        put("dead", "You died", "Вы погибли", "Has muerto", "Nie żyjesz");
        put("equip", "Equip", "Надеть", "Equipar", "Załóż");
        put("favorite", "Favorite", "Избранное", "Favorito", "Do ulubionych");
        put("unfavorite", "Unfavorite", "Снять избранное", "Quitar favorito", "Usuń z ulubionych");
        put("split_one", "Split 1", "Взять 1", "Tomar 1", "Weź 1");
        put("split_half", "Split half", "Половину", "Tomar la mitad", "Weź połowę");
        put("drop", "Drop", "Выбросить", "Tirar", "Wyrzuć");
        put("trash", "Delete", "Удалить", "Eliminar", "Usuń");
        put("trash_confirm", "Tap again to delete", "Нажми ещё раз, чтобы удалить", "Toca otra vez para eliminar", "Dotknij ponownie, aby usunąć");
        put("close", "Close", "Закрыть", "Cerrar", "Zamknij");
        put("sort", "Sort", "Сортировка", "Ordenar", "Sortuj");
        put("heal", "Heal", "Лечение", "Curar", "Leczenie");
        put("mana_potion", "Mana", "Мана", "Maná", "Mana");
        put("buff", "Buffs", "Баффы", "Efectos", "Wzmocnienia");
        put("pick_empty", "Tap an empty slot", "Выбери пустой слот", "Toca una ranura vacía", "Dotknij pustego pola");
        put("value", "Value", "Стоимость", "Valor", "Wartość");
        put("damage", "damage", "урон", "de daño", "pkt. obrażeń");
        put("crit", "critical chance", "шанс крита", "prob. de crítico", "szansy na trafienie krytyczne");
        put("speed", "use time", "скорость", "tiempo de uso", "czas użycia");
        put("defense", "defense", "защита", "de defensa", "pkt. obrony");
        put("pick_power", "pickaxe power", "сила кирки", "potencia de pico", "mocy kilofa");
        put("axe_power", "axe power", "сила топора", "potencia de hacha", "mocy siekiery");
        put("hammer_power", "hammer power", "сила молота", "potencia de martillo", "mocy młota");
        put("heals", "restores life", "лечит", "restaura vida", "przywraca życie");
        put("restores_mana", "restores mana", "восстанавливает ману", "restaura maná", "przywraca manę");
        put("uses_mana", "uses mana", "расход маны", "consume maná", "zużywa manę");
        put("knockback", "knockback", "отбрасывание", "retroceso", "odrzut");
        put("melee", "melee", "ближний бой", "cuerpo a cuerpo", "w zwarciu");
        put("ranged", "ranged", "дальний бой", "a distancia", "dystansowe");
        put("magic", "magic", "магия", "mágico", "magia");
        put("summon", "summon", "призыв", "de invocación", "przywołanie");
        put("ingredients", "Ingredients", "Материалы", "Ingredientes", "Składniki");
        put("requires", "Requires", "Требуется", "Requiere", "Wymaga");
        put("have", "have", "есть", "tienes", "masz");
        put("hold_craft", "Hold to craft more", "Удерживай, чтобы создавать ещё", "Mantén pulsado para fabricar más", "Przytrzymaj, aby wytworzyć więcej");
        put("water", "Water nearby", "Рядом вода", "Agua cerca", "Woda w pobliżu");
        put("honey", "Honey nearby", "Рядом мёд", "Miel cerca", "Miód w pobliżu");
        put("lava", "Lava nearby", "Рядом лава", "Lava cerca", "Lawa w pobliżu");
        put("snow", "Snow biome", "Снежный биом", "Bioma nevado", "Śnieżny biom");
        put("talking", "Conversation", "Разговор", "Conversación", "Rozmowa");
        put("zone_use", "Use / Equip / Summon", "Применить / Надеть / Призвать", "Usar / Equipar / Invocar", "Użyj / Załóż / Przyzwij");
        put("zone_drop", "Drop", "Выбросить", "Tirar", "Wyrzuć");
        put("zone_trash", "Trash", "В мусор", "A la basura", "Do kosza");
        put("mod_damage", "damage", "урона", "de daño", "obrażeń");
        put("mod_crit", "critical strike chance", "шанс крит. удара", "prob. de golpe crítico", "szansy na trafienie krytyczne");
        put("mod_speed", "speed", "скорость", "velocidad", "szybkości");
        put("mod_mana", "mana cost", "расход маны", "coste de maná", "kosztu many");
        put("mod_size", "size", "размер", "tamaño", "rozmiaru");
        put("mod_velocity", "velocity", "скорость снаряда", "velocidad del proyectil", "prędkości pocisku");
        put("mod_knockback", "knockback", "отбрасывание", "retroceso", "odrzutu");
        put("zone_fav", "Favorite", "В избранное", "A favoritos", "Do ulubionych");
        put("trash_slot", "Trash", "Мусор", "Basura", "Kosz");
        put("no_room", "No free slot", "Нет свободного слота", "No hay espacio libre", "Brak wolnego miejsca");
        put("use", "Use", "Применить", "Usar", "Użyj");
        put("take", "Take", "Забрать", "Tomar", "Zabierz");
        put("deposit", "Put in chest", "В сундук", "Guardar en el cofre", "Włóż do skrzyni");
        put("chest", "Chest", "Сундук", "Cofre", "Skrzynia");
        put("piggy", "Piggy Bank", "Копилка", "Hucha", "Skarbonka");
        put("safe", "Safe", "Сейф", "Caja fuerte", "Sejf");
        put("forge", "Defender's Forge", "Кузня защитника", "Forja del defensor", "Kuźnia obrońcy");
        put("voidv", "Void Vault", "Хранилище бездны", "Bóveda del vacío", "Skarbiec pustki");
        put("c_loot", "Loot all", "Забрать всё", "Tomar todo", "Zabierz wszystko");
        put("c_deposit", "Deposit all", "Положить всё", "Guardar todo", "Włóż wszystko");
        put("c_quick", "Quick stack", "Сложить сюда", "Apilar rápido", "Dołóż do stosów");
        put("c_restock", "Restock", "Пополнить", "Reponer", "Uzupełnij");
        put("c_sort", "Sort", "Сортировать", "Ordenar", "Sortuj");
        put("c_close", "Close", "Закрыть", "Cerrar", "Zamknij");
        put("stack_of", "Stack", "Стопка", "Cantidad", "Liczba sztuk");
        put("ft", "ft", "фт", "pies", "st.");
        put("east", "East", "на восток", "al este", "na wschód");
        put("west", "West", "на запад", "al oeste", "na zachód");
        put("below", "below surface", "ниже поверхности", "bajo la superficie", "pod powierzchnią");
        put("above", "above surface", "над поверхностью", "sobre la superficie", "nad powierzchnią");
        put("wind", "Wind", "Ветер", "Viento", "Wiatr");
        put("rain_on", "Rain", "Дождь", "Lluvia", "Deszcz");
        put("buffs", "Buffs", "Эффекты", "Efectos", "Efekty");
        put("select_recipe", "Choose a recipe", "Выбери рецепт", "Elige una receta", "Wybierz recepturę");
        put("shop", "Shop", "Магазин", "Tienda", "Sklep");
        put("buy", "Buy", "Купить", "Comprar", "Kup");
        put("sell", "Sell", "Продать", "Vender", "Sprzedaj");
        put("open_shop", "Open shop", "Открыть магазин", "Abrir tienda", "Otwórz sklep");
        put("close_shop", "Close shop", "Закрыть магазин", "Cerrar tienda", "Zamknij sklep");
        put("merchant", "Merchant", "Торговец", "Comerciante", "Kupiec");
        put("Snow", "Snow", "Снег", "Nieve", "Śnieg");
        put("Jungle", "Jungle", "Джунгли", "Jungla", "Dżungla");
        put("Corrupt", "Corruption", "Порча", "Corrupción", "Skażenie");
        put("Crimson", "Crimson", "Багрянец", "Carmesí", "Szkarłat");
        put("Hallow", "Hallow", "Освящение", "Bendición", "Święta Kraina");
        put("Desert", "Desert", "Пустыня", "Desierto", "Pustynia");
        put("UndergroundDesert", "Underground Desert", "Подземная пустыня", "Desierto subterráneo", "Podziemna pustynia");
        put("Glowshroom", "Glowing Mushrooms", "Светящиеся грибы", "Setas luminosas", "Świecące grzyby");
        put("Dungeon", "Dungeon", "Данж", "Mazmorra", "Loch");
        put("Meteor", "Meteorite", "Метеорит", "Meteorito", "Meteoryt");
        put("Graveyard", "Graveyard", "Кладбище", "Cementerio", "Cmentarz");
        put("Beach", "Beach", "Пляж", "Playa", "Plaża");
        put("Hive", "Hive", "Улей", "Colmena", "Ul");
        put("LihzhardTemple", "Jungle Temple", "Храм джунглей", "Templo de la jungla", "Świątynia dżungli");
        put("Granite", "Granite", "Гранит", "Granito", "Granit");
        put("Marble", "Marble", "Мрамор", "Mármol", "Marmur");
        put("Sandstorm", "Sandstorm", "Песчаная буря", "Tormenta de arena", "Burza piaskowa");
        put("surface", "Surface", "Поверхность", "Superficie", "Powierzchnia");
        put("underground", "Underground", "Подземелье", "Subsuelo", "Podziemia");
        put("caverns", "Caverns", "Пещеры", "Cavernas", "Jaskinie");
        put("space", "Space", "Космос", "Espacio", "Kosmos");
        put("underworld", "Underworld", "Преисподняя", "Inframundo", "Piekło");
        put("language", "Language", "Язык", "Idioma", "Język");
        put("language_auto", "Automatic", "Автоматически", "Automático", "Automatycznie");
        put("medals", "Defender Medals", "Медали защитника", "Medallas del defensor", "Medale obrońcy");
    }

    private Strings() { }

    private static void put(String key, String en, String ru, String es, String pl) {
        TABLE.put(key, new String[]{en, ru, es, pl});
    }

    static Language language() {
        return language;
    }

    static void setLanguage(Language value) {
        language = value;
    }

    static String get(String key) {
        String[] value = TABLE.get(key);
        return value == null ? key : value[language.column];
    }

    static String zone(String key) {
        switch (key) {
            case "SkyHeight": return get("space");
            case "OverworldHeight": return get("surface");
            case "DirtLayerHeight": return get("underground");
            case "RockLayerHeight": return get("caverns");
            case "UnderworldHeight": return get("underworld");
            default: return get(key);
        }
    }
}
