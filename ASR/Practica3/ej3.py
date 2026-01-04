#!/usr/bin/env python3
# Copyright (c) 2025 Adrián Quiroga Linares Lectura y referencia permitidas; reutilización y plagio prohibidos


import argparse

def kmeans(numeros, K):
    centros = numeros[:K]
    etiquetas = [0] * len(numeros)

    while True:
        centrosViejos = list(centros)
        for i in range(len(numeros)):
            distanciaMin = float('inf')
            jMin = -1
            for j in range(K):
                distancia = abs(numeros[i] - centros[j])
                if distancia < distanciaMin:
                    distanciaMin = distancia
                    jMin = j
            etiquetas[i] = jMin + 1  

        centros = [0] * K
        longitudes = [0] * K
        for i in range(len(numeros)):
            j = etiquetas[i] - 1
            centros[j] += numeros[i]
            longitudes[j] += 1

        for j in range(K):
            if longitudes[j] > 0:
                centros[j] = centros[j] / longitudes[j]
            else:
                centros[j] = centrosViejos[j]

        if centros == centrosViejos:
            break

    return etiquetas


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("archivo")
    parser.add_argument("K")
    args=parser.parse_args()

    with open(args.archivo) as f:
        numeros=[int(line.strip()) for line in f if line.strip()]
    if int(args.K) < 1 or int(args.K) > len(numeros):
        print("K debe ser positivo y menor o igual al número de elementos.")
        return
    
    etiquetas=kmeans(numeros, int(args.K))

    for numero, etiqueta in zip(numeros,etiquetas):
        print(f"{numero}\t{etiqueta}")

        
if __name__ == "__main__":
    main()
                



