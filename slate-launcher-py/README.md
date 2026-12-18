# Slate Launcher (Python)

Минималистичный лаунчер под **Minecraft 1.21.11 + Fabric Loader 0.18.1** на чистом `tkinter` + `minecraft-launcher-lib`, в спокойной графитовой палитре под `Slate Visuals`.

## Запуск
Нужен Python 3.10+.

```bash
pip install -r requirements.txt
python main.py
```

## Сборка в один `.exe` на Windows
```powershell
pip install pyinstaller
pyinstaller --onefile --windowed --name SlateLauncher main.py
```

Готовый файл появится в `dist\SlateLauncher.exe`.
