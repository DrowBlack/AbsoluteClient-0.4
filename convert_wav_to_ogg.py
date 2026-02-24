import os
import subprocess
import sys

# WAV dosyalarının bulunduğu klasör
sounds_dir = "src/client/resources/assets/absolute/sounds"

# WAV dosyalarını bul
wav_files = [
    "akroff.wav",
    "akron.wav", 
    "bell.wav",
    "bonk.wav",
    "bubble.wav",
    "metallic.wav",
    "nuron.wav"
]

print("WAV to OGG Converter")
print("=" * 50)
print("\nBu script WAV dosyalarını OGG formatına çevirir.")
print("ffmpeg gereklidir. Eğer yüklü değilse:")
print("  - Windows: https://ffmpeg.org/download.html")
print("  - Chocolatey: choco install ffmpeg")
print("  - Scoop: scoop install ffmpeg")
print("\nDevam etmek için ffmpeg'i yükleyin ve tekrar çalıştırın.")
print("\nAlternatif: Online converter kullanabilirsiniz:")
print("  - https://convertio.co/wav-ogg/")
print("  - https://cloudconvert.com/wav-to-ogg")
print("\nDönüştürülecek dosyalar:")
for wav in wav_files:
    print(f"  - {wav}")
print("\nDönüştürme tamamlandıktan sonra WAV dosyalarını silin.")
