#!/usr/bin/env python3
# Copyright (c) 2025 Adrián Quiroga Linares Lectura y referencia permitidas; reutilización y plagio prohibidos


import argparse
import sys
import re
import os


# Función que verifica los argumentos que envía el usuario
def comprobarArgumentos():
    # Creo el parser 
    parser = argparse.ArgumentParser(description="Extraccion de funciones")  
    # Añado los argumentos y le pongo que es obligatorio incluir las opciones -i (input) y -o (output)
    parser.add_argument("-i", required=True, metavar="I", help="fichero de entrada") 
    parser.add_argument("-o", required=True, metavar="O", help="fichero de salida")

    #Muestro la ayuda directamente si no hay argumentos
    if len(sys.argv) == 1:
        parser.print_help(sys.stderr)
        sys.exit(1)

    args = parser.parse_args()

    return args


# Función que va a agrupar las lineas de las funciones según el tipo de función 
def clasificarFunciones(lineas):
    funcionesVoid = []
    funcionesFloat = []
    otrasLineas = []
    buffer = []

    # Creo los objetos de expresiones regulares que siguen patrones 
    # r'' indica que es una expresion raw 
    # ^ indica el inicio de la linea
    # \s* indica espacio y tabuladores
    # void / float / int / #include el tipo de linea 
    # \s+ admite varios espacios 
    # ([a-zA-Z_] le indico que el nombre de la función puede empezar por _ o por una letra mayúscula o mayúscula
    # [a-zA-Z_0-9])* le indico que el nombre de la función puede continuar con varios caracteres, los parentesis permiten crear un grupo para extraer el nombre completo 
    # \s* de nuevo varios espacios 
    # \(.*\) uso los caracteres de escape para que detecte los paréntesis de los args de la función y con .* que puede haber cualquier cosa dentro pero será irrelevante
    # \s*$ cierre con varios espacios o tabs y fin de linea 
    reVoid = re.compile(r'^\s*void\s+([a-zA-Z_][a-zA-Z_0-9]*)\s*\(.*\)\s*$') 
    reFloat = re.compile(r'^\s*float\s+([a-zA-Z_][a-zA-Z_0-9]*)\s*\(.*\)\s*$')
    reInt = re.compile(r'^\s*int\s+([a-zA-Z_][a-zA-Z_0-9]*)\s*\(.*\)\s*$')
    reInclude = re.compile(r'^\s*#include.*')

    i = 0
    n = len(lineas)
    while i < n:
        linea = lineas[i]

        # En caso de ser del tipo de include lo añado en otras lineas
        if reInclude.match(linea):
            otrasLineas.append(linea)
            i += 1

        # Si es una función del tipo void, extraigo el bloque entero y añado en otrasLineas el include
        elif reVoid.match(linea):
            # Almaceno el nombre de la función usando group(1) que coge lo que declare en la expresión entre paréntesis 
            nombreFunc = reVoid.match(linea).group(1)

            # Buffer donde voy a almacenar todas las líneas de la función 
            buffer = [linea]
            i += 1

            # Guardo el cuerpo de la función hasta que aparezca otra función o include 
            while i < n and not (reVoid.match(lineas[i]) or reFloat.match(lineas[i]) or reInt.match(lineas[i]) or reInclude.match(lineas[i])):
                # Añado la línea al buffer 
                buffer.append(lineas[i])
                i += 1
            
            # Almaceno una dupla formada por el nomvre de la función y las líneas de la Función 
            funcionesVoid.append((nombreFunc, buffer))

            # Meto en otras líneas el correspondiente include de esta función 
            otrasLineas.append(f'#include "void/{nombreFunc}.c"\n\n')

        # Realizo lo mismo con las funciones float 
        elif reFloat.match(linea):
            nombreFunc = reFloat.match(linea).group(1)
            buffer = [linea]
            i += 1
            while i < n and not (reVoid.match(lineas[i]) or reFloat.match(lineas[i]) or reInt.match(lineas[i]) or reInclude.match(lineas[i])):
                buffer.append(lineas[i])
                i += 1
            funcionesFloat.append((nombreFunc, buffer))
            otrasLineas.append(f'#include "float/{nombreFunc}.c"\n\n')

        # Las funciones tipo int las guardo en otras líneas, además no es necesario guardar su nombre 
        elif reInt.match(linea):
            buffer = [linea]
            i += 1
            while i < n and not (reVoid.match(lineas[i]) or reFloat.match(lineas[i]) or reInt.match(lineas[i]) or reInclude.match(lineas[i])):
                buffer.append(lineas[i])
                i += 1
            
            # Uso extend para que otrasLineas incorpore las líneas, no un array de lineas 
            otrasLineas.extend(buffer)
        else:
            otrasLineas.append(linea)
            i += 1

    #Devuelvo las líneas clasificadas 
    return funcionesVoid, funcionesFloat, otrasLineas

# Función encargada de crear los subdirectorios si es que no existen e imprimir en los archivos las funciones clasificadas
def guardarFunciones(subdir, funciones):
    
    #Creo el subdirectorio en caso de que no exista 
    os.makedirs(subdir, exist_ok=True)

    # Recorro las duplas de funciones 
    for nombre, cuerpo in funciones:

        # Declaro la ruta del archivo 
        path = f"{subdir}/{nombre}.c"

        #Solo escribo en el archivo si este no existía 
        if not os.path.exists(path):
            try:
                with open(path, "w") as f:

                    #Escribo el cuerpo de la funcion en el archivo 
                    f.writelines(cuerpo)
            except Exception as e:
                print(f"Error al escribir {path}: {e}", file=sys.stderr)
                sys.exit(1)

# Función principal que llama al resto 
def main():
    args = comprobarArgumentos()

    # Intento leer el archivo de entrada 
    try:
        with open(args.i, "r") as f:
            lineas = f.readlines()
    except IOError:
        print(f"No puedo abrir {args.i}")
        sys.exit(1)

    # Consigo mis lineas clasificadas
    funcionesVoid, funcionesFloat, otrasLineas = clasificarFunciones(lineas)
    guardarFunciones("void", funcionesVoid)
    guardarFunciones("float", funcionesFloat)

    # Escribo las otras lineas en el archivo de salida 
    try:
        with open(args.o, "w") as fout:
            fout.writelines(otrasLineas)
    except Exception as e:
        print(f"Error al escribir {args.o}: {e}", file=sys.stderr)
        sys.exit(1)

# Evita que la función main sea llamada desde otro archivo mediante un import
if __name__ == "__main__":
    main()
