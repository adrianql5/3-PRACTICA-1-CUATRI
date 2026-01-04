#!/bin/bash
# Copyright (c) 2025 Adrián Quiroga Linares Lectura y referencia permitidas; reutilización y plagio prohibidos

cp /etc/shadow.ori /etc/shadow
cp /etc/passwd.ori /etc/passwd 
cp /etc/group.ori /etc/group
cp /etc/gshadow.ori /etc/gshadow
rm -Rf /home/gerencia /home/administracion /home/programacion /home/sistemas /home/comercial /home/rrhh /home/contabilidad /home/comun
