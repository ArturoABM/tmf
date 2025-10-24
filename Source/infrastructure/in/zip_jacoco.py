import os
import zipfile
from pathlib import Path

def generar_zip_jacoco(ruta_base: str, nombre_zip_salida: str):
    """
    Busca recursivamente todos los archivos 'index.html' dentro de 'ruta_base',
    y los agrega a un archivo ZIP con nombres basados en su ruta relativa.

    Ejemplo:
        Si se encuentra en 'moduloA/build/reports/jacoco/index.html',
        se guardará en el ZIP como 'moduloA_build_reports_jacoco_index.html'.

    Parámetros:
        ruta_base (str): Directorio raíz desde donde buscar.
        nombre_zip_salida (str): Nombre del archivo ZIP de salida.
    """
    ruta_base = Path(ruta_base).resolve()
    archivos_encontrados = list(ruta_base.rglob("index.html"))

    if not archivos_encontrados:
        print("No se encontraron archivos 'index.html' en la ruta especificada.")
        return

    with zipfile.ZipFile(nombre_zip_salida, 'w', zipfile.ZIP_DEFLATED) as zipf:
        for archivo in archivos_encontrados:
            # Obtener la ruta relativa respecto a ruta_base
            ruta_relativa = archivo.relative_to(ruta_base)
            # Convertir la ruta a una cadena y reemplazar separadores por '_'
            nombre_en_zip = str(ruta_relativa).replace(os.sep, '_')
            # Escribir el archivo en el ZIP con el nuevo nombre
            zipf.write(archivo, arcname=nombre_en_zip)
            print(f"Agregado: {archivo} -> {nombre_en_zip}")

    print(f"\nArchivo ZIP generado: {nombre_zip_salida}")

if __name__ == "__main__":
    # Puedes modificar estas rutas según tus necesidades
    RUTA_BASE = "."  # Directorio actual, o especifica otra ruta
    NOMBRE_ZIP = "jacoco_reports.zip"

    generar_zip_jacoco(RUTA_BASE, NOMBRE_ZIP)