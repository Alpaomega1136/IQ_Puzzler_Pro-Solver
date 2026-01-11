# Tucil1 - IQ Puzzler Pro

## Penjelasan Singkat
Program ini adalah solver IQ Puzzler Pro berbasis brute force / exhaustive search dengan DFS/backtracking.
Mendukung mode DEFAULT, CUSTOM, dan PYRAMID. Tersedia GUI (JavaFX) dan mode CLI.

## Requirement dan Instalasi
- Java JDK 25
- Maven 3.9+ (untuk build/run GUI)
- JavaFX diambil otomatis lewat Maven (openjfx 25)

## Cara Kompilasi
```
mvn -q -DskipTests compile
```

## Cara Menjalankan dan Menggunakan
### GUI
```
mvn javafx:run
```
Langkah:
1) Isi N, M, P dan pilih mode.
2) (CUSTOM) isi papan custom.
3) Isi blok puzzle pada area input.
4) Klik SOLVE. Opsi Save TXT/PNG tersedia setelah solusi ditemukan.
5) Gunakan tombol Load TXT untuk memuat input dari file.

### CLI
Jalankan setelah compile:
```
java -cp target/classes app.Main
```
Format input:
```
N M P
MODE
<custom board jika MODE=CUSTOM, N baris>
<daftar blok>
```
MODE: DEFAULT / CUSTOM / PYRAMID

## Author
Nama: Raymond Jonathan Dwi Putra Julianto
NIM: 13524059
