#!/usr/bin/env bash
set -e

javac -d out $(find src -name "*.java")
TMP_DIR=$(mktemp -d)
trap "rm -rf $TMP_DIR" EXIT

echo "=== 1. REFERANS SENARYO TESTLERI ==="
cat << 'MAP' > "$TMP_DIR/ref_harita.txt"
BOYUT 12 8
ENERJI 20
ROBOT 1 KIZAKLI
ROBOT 2 PALETLI
ROBOT 3 HAVALI
ROBOT 4 SICRAYAN
HARITA
1.I.TTTT.IIH
..IK.......H
2.IK.IIX...H
..I.K......H
3...K..III.H
.........T.H
4.~~~~IIII.H
..KKKK...T.H
MAP

printf "ILERI 11\n" > "$TMP_DIR/k1.txt"
OUT1=$(java -cp out motor.Main "$TMP_DIR/ref_harita.txt" "$TMP_DIR/k1.txt" --nogui)
echo "$OUT1" | grep -q "TESLIM 2" && echo "$OUT1" | grep -q "KALAN_ENERJI 43" && echo "[OK] Referans Test 1 (2, 43)"

printf "ILERI 6\nSAG\nILERI 2\nSOL\nILERI 11\n" > "$TMP_DIR/k2.txt"
OUT2=$(java -cp out motor.Main "$TMP_DIR/ref_harita.txt" "$TMP_DIR/k2.txt" --nogui)
echo "$OUT2" | grep -q "TESLIM 3" && echo "$OUT2" | grep -q "KALAN_ENERJI 33" && echo "[OK] Referans Test 2 (3, 33)"

printf "SOL\nILERI 1\nSAG\nILERI 11\n" > "$TMP_DIR/k3.txt"
OUT3=$(java -cp out motor.Main "$TMP_DIR/ref_harita.txt" "$TMP_DIR/k3.txt" --nogui)
echo "$OUT3" | grep -q "TESLIM 4" && echo "$OUT3" | grep -q "KALAN_ENERJI 26" && echo "[OK] Referans Test 3 (4, 26)"

echo ""
echo "=== 2. SIMULASYON UC DURUM (EDGE-CASE) TESTLERI ==="
# Senaryo A:
# - R1 (YUZEN) metan golunden (~) gecer ve H'ye girip haritadan kalkar (yol acilir).
# - R2 (PALETLI) R1'in bosalttigi yoldan gol onune kadar gelir ama golde durur.
# - R3 (SICRAYAN) kayanin (K) uzerinden tek adimda rampaya (H) atlar.
# - R4 (PALETLI) enerjisi yetmedigi icin ENERJISIZ olur ve haritada kalarak R5'in onunu tikar.
# - R6 (HAVALI) lav zemininden (L) gecer, toz firtinasinda (T) savrulur.
cat << 'MAP' > "$TMP_DIR/edge_harita.txt"
BOYUT 6 5
ENERJI 5
ROBOT 1 YUZEN
ROBOT 2 PALETLI
ROBOT 3 SICRAYAN
ROBOT 4 PALETLI
ROBOT 5 PALETLI
ROBOT 6 HAVALI
HARITA
12~..H
3..KH.
54KK.H
6LT..H
......
MAP

printf "ILERI 5\n" > "$TMP_DIR/edge_komut.txt"
EDGE_OUT=$(java -cp out motor.Main "$TMP_DIR/edge_harita.txt" "$TMP_DIR/edge_komut.txt" --nogui)
echo "$EDGE_OUT"
echo "$EDGE_OUT" | grep -q "ROBOT 1 YUZEN KONUM 5 0 YON E ENERJI 1 DURUM TESLIM" && echo "[OK] R1 Yuzen gol gecti ve teslim etti"
echo "$EDGE_OUT" | grep -q "ROBOT 2 PALETLI KONUM 1 0 YON E ENERJI 4 DURUM AKTIF" && echo "[OK] R2 bosalan kareye girdi, golde durdu"
echo "$EDGE_OUT" | grep -q "ROBOT 3 SICRAYAN KONUM 4 1 YON E ENERJI 1 DURUM TESLIM" && echo "[OK] R3 kayadan rampaya atladi"
echo "$EDGE_OUT" | grep -q "ROBOT 4 PALETLI KONUM 2 2 YON E ENERJI 2 DURUM ENERJISIZ" && echo "[OK] R4 enerjisiz kaldi"
echo "$EDGE_OUT" | grep -q "ROBOT 5 PALETLI KONUM 1 2 YON E ENERJI 4 DURUM AKTIF" && echo "[OK] R5 enerjisiz R4'e carpip durdu"
echo "$EDGE_OUT" | grep -q "ROBOT 6 HAVALI KONUM 1 3 YON E ENERJI 2 DURUM AKTIF" && echo "[OK] R6 lav gecti, firtinada savruldu"

echo ""
echo "=== 3. HATALI DOSYA VE ISTISNA TESTLERI ==="
hata_bekle() {
    local ad="$1"
    local h_dosya="$2"
    local k_dosya="$3"
    local cikti
    cikti=$(java -cp out motor.Main "$h_dosya" "$k_dosya" --nogui 2>&1)
    if echo "$cikti" | grep -qE "(Harita Hatasi|Komut Hatasi) \[Satir [0-9]+\]:"; then
        echo "[OK] $ad -> $cikti"
    else
        echo "[HATA] $ad yakalanamadi! Cikti: $cikti"
        exit 1
    fi
}

# Komut hatalari
printf "ILERI 0\n" > "$TMP_DIR/bad_k1.txt"
hata_bekle "ILERI 0" "$TMP_DIR/ref_harita.txt" "$TMP_DIR/bad_k1.txt"

printf "ILERI 100\n" > "$TMP_DIR/bad_k2.txt"
hata_bekle "ILERI 100" "$TMP_DIR/ref_harita.txt" "$TMP_DIR/bad_k2.txt"

printf "SAG 2\n" > "$TMP_DIR/bad_k3.txt"
hata_bekle "Parametreli SAG" "$TMP_DIR/ref_harita.txt" "$TMP_DIR/bad_k3.txt"

printf "SOL\nZIPLA\n" > "$TMP_DIR/bad_k4.txt"
hata_bekle "Bilinmeyen Komut (Satir 2)" "$TMP_DIR/ref_harita.txt" "$TMP_DIR/bad_k4.txt"

# Harita hatalari
printf "BOYUT 3 2\nENERJI 10\nROBOT 1 PALETLI\nHARITA\n1Z.\n..H\n" > "$TMP_DIR/bad_h1.txt"
hata_bekle "Harita disi karakter 'Z'" "$TMP_DIR/bad_h1.txt" "$TMP_DIR/k1.txt"

printf "BOYUT 3 2\nENERJI 10\nROBOT 1 PALETLI\nHARITA\n1.1\n..H\n" > "$TMP_DIR/bad_h2.txt"
hata_bekle "Ikinci bir '1' karakteri" "$TMP_DIR/bad_h2.txt" "$TMP_DIR/k1.txt"

printf "BOYUT 3 2\nENERJI 10\nROBOT 1 PALETLI\nHARITA\n12.\n..H\n" > "$TMP_DIR/bad_h3.txt"
hata_bekle "Tanimsiz robot '2' haritada" "$TMP_DIR/bad_h3.txt" "$TMP_DIR/k1.txt"

printf "BOYUT 3 2\nENERJI 10\nROBOT 1 PALETLI\nROBOT 2 HAVALI\nHARITA\n1..\n..H\n" > "$TMP_DIR/bad_h4.txt"
hata_bekle "Tanimli robot haritada eksik" "$TMP_DIR/bad_h4.txt" "$TMP_DIR/k1.txt"

printf "BOYUT 3 2\nENERJI 10\nROBOT 1 PALETLI\nHARITA\n1..\n....H\n" > "$TMP_DIR/bad_h5.txt"
hata_bekle "Yanlis satir genisligi" "$TMP_DIR/bad_h5.txt" "$TMP_DIR/k1.txt"

printf "BOYUT 3 2\nENERJI 10\nROBOT 1 PALETLI\nHARITA\n1..\n" > "$TMP_DIR/bad_h6.txt"
hata_bekle "Eksik harita satiri" "$TMP_DIR/bad_h6.txt" "$TMP_DIR/k1.txt"

printf "BOYUT 3 2\nENERJI 10\nHARITA\n...\n..H\n" > "$TMP_DIR/bad_h7.txt"
hata_bekle "Hic robot tanimlanmamis" "$TMP_DIR/bad_h7.txt" "$TMP_DIR/k1.txt"

echo ""
echo "TUM TESTLER BASARIYLA TAMAMLANDI!"
