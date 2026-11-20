GEZEGEN POSTACILARI - DERLEME VE CALISTIRMA

1. Windows (CMD) Uzerinden:
   calistir.bat harita.txt komutlar.txt
   (Sadece kesin ciktiyi gormek icin sonuna --notui eklenebilir)

2. Linux / macOS Uzerinden:
   bash calistir.sh harita.txt komutlar.txt

3. Manuel Derleme ve Calistirma:
   javac -d out src/util/*.java src/exception/*.java src/body/*.java src/terrain/*.java src/command/*.java src/model/*.java src/ui/*.java src/engine/*.java
   java -cp out engine.Main harita.txt komutlar.txt
