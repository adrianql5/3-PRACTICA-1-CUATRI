#!/bin/bash
# Copyright (c) 2025 Adrián Quiroga Linares Lectura y referencia permitidas; reutilización y plagio prohibidos


sed -r 's/^([0-9]{1,3})([0-9])([0-9]{2})$/\1,\2 k/' "$1" |
  sed -r 's/^([0-9]{1,3})([0-9])([0-9]{5})$/\1,\2 M/' |
  sed -r 's/^([0-9])([0-9])([0-9]{8})$/\1,\2 G/'
