#!/bin/bash
# Copyright (c) 2025 Adrián Quiroga Linares Lectura y referencia permitidas; reutilización y plagio prohibidos


# Array con los departamentos
departamentos=("gerencia" "administracion" "programacion" "sistemas" "comercial" "rrhh" "contabilidad")

# Creo los grupos de los departamentos
for dept in "${departamentos[@]}"; do
  if ! getent group "$dept" >/dev/null 2>&1; then
    groupadd "$dept"
  fi
done

# Creo los grupos adicionales
if ! getent group "jefes" >/dev/null 2>&1; then
  groupadd jefes
fi

if ! getent group "empleados" >/dev/null 2>&1; then
  groupadd empleados
fi

# Creo los directorios de departamentos
for dept in "${departamentos[@]}"; do
  dir="/home/$dept"
  if [ ! -d "$dir" ]; then
    mkdir -p "$dir"
    chown root:"$dept" "$dir"
    chmod 750 "$dir"
  fi
done

# Creo los subdirectorios work
for dept in "${departamentos[@]}"; do
  work_dir="/home/$dept/work"
  if [ ! -d "$work_dir" ]; then
    mkdir -p "$work_dir"
    chown root:"$dept" "$work_dir"
    chmod 770 "$work_dir"
  fi
done

# Creo el directorio comun a todos
comun="/home/comun"
if [ ! -d "$comun" ]; then
  mkdir -p "$comun"
  chown root:root "$comun"
  chmod 1777 "$comun"
fi

# Creo el directorio comun a los jefes
comun_jefes="/home/comun/comunJefes"
if [ ! -d "$comun_jefes" ]; then
  mkdir -p "$comun_jefes"
  chown root:jefes "$comun_jefes"
  chmod 1770 "$comun_jefes"
fi
