# GitHub-қа жариялау (Windows)

## 1. Архивті ашу
ZIP файлын Downloads ішінен тауып, оң жақ батырма → Extract All (Извлечь всё). `school-management-system` папкасын ашыңыз. Ішінде README.md, pom.xml, src, database және басқа папкалар болуы тиіс.

## 2. Репозиторий құру
1. https://github.com/new ашыңыз және өз аккаунтыңызға кіріңіз.
2. Repository name: `school-management-system`.
3. Description: `School Management System — Java and PostgreSQL database project`.
4. Public (егер оқытушыға ашық сілтеме қажет болса) немесе Private (қолжетімділікті өзіңіз басқарасыз). Тек анонимделген осы нұсқаны жариялаңыз.
5. Add README параметрін қоспаңыз: дайын README бар. .gitignore және License да әзірше қоспауға болады.
6. Create repository басыңыз.

## 3. Браузерден файлдарды жүктеу
Жаңа бос репозиторийде `uploading an existing file` сілтемесін басыңыз. Егер репозиторий бос емес болса, Add file → Upload files. Архивті емес, ашылған `school-management-system` папкасының ішіндегі барлық файл мен папканы таңдаңыз да браузердегі жүктеу алаңына сүйреңіз. `.gitignore` көрінсе оны да қосыңыз. Қажет болса бірнеше топпен жүктеңіз. Commit message: `Add complete School Management System project`. Commit changes басыңыз. Егер жаңа branch сұралса, pull request жасап main-ға merge етіңіз.

## 4. Тексеру
Code бетіне қайтып, README.md автоматты түрде көрсетілгенін, database/queries/case/docs/presentation/results/src папкалары ашылатынын тексеріңіз. Оқытушыға браузердің репозиторий сілтемесін көшіріп жіберіңіз. GitHub Pages Java/PostgreSQL серверін автоматты іске қоспайды.

## Балама: Git арқылы
Git орнатылған болса, файлдардың ішкі түбірінде PowerShell ашыңыз. `USERNAME` орнына GitHub логиніңізді жазыңыз. Жаңа бос репозиторийге:

```bash
git init
git add .
git commit -m "Add complete School Management System project"
git branch -M main
git remote add origin https://github.com/USERNAME/school-management-system.git
git push -u origin main
```

Егер Git авторын сұраса, `git config --global user.name "Your Name"` және `git config --global user.email "your-email"` (GitHub email немесе noreply) баптаңыз. GitHub арқылы авторизация жасаңыз; PostgreSQL паролін GitHub-қа енгізбеңіз.

Ресми нұсқаулық: https://docs.github.com/en/repositories/working-with-files/managing-files/adding-a-file-to-a-repository
