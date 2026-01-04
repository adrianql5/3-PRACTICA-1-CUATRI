#!/bin/bash
# Copyright (c) 2025 Adrián Quiroga Linares Lectura y referencia permitidas; reutilización y plagio prohibidos


paste -d '\n' <(nl -ba -s ' ' "$1") <(nl -ba -s ' ' "$2") | uniq -u | awk '
NR % 2 == 1 {
    num = $1
    txt1 = $0
    sub("[0-9]+ ", "", txt1)
    next
}
NR % 2 == 0 {
    txt2 = $0
    sub("[0-9]+ ", "", txt2)
    print "* Las lineas " num " difieren"
    print "<- " txt1
    print "-> " txt2
}
'
