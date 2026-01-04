#!/usr/bin/env python3
# Copyright (c) 2025 Adrián Quiroga Linares Lectura y referencia permitidas; reutilización y plagio prohibidos


import argparse
import sys
import subprocess
import pwd
import grp
import string
import random
from passlib.hash import md5_crypt

departamentos = ["gerencia", "administracion", "programacion", "sistemas", "comercial", "rrhh", "contabilidad"]


# Verifica si un usuario ya existe en el sistema
def usuarioExiste(usuario):
    try:
        pwd.getpwnam(usuario)
        return True
    except KeyError:
        return False

# Verifica si un grupo existe en el sistema.
def grupoExiste(grupo):
    try:
        grp.getgrnam(grupo)
        return True
    except KeyError:
        return False

# Genera una contraseña aleatoria de 10 caracteres.
def generarPasswordAleatoria():
    caracteres = string.ascii_letters + string.digits + "!@#$%&*+_\\{}/"
    return ''.join(random.choice(caracteres) for _ in range(10))


# Crea los enlaces simbólicos necesarios en el home del usuario.
def crearEnlacesSimbolicos(usuario, departamento, esJefe, homeDir):
    # Enlace a work del departamento
    cmdWork = ["ln", "-s", f"/home/{departamento}/work", f"{homeDir}/work"]
    subprocess.run(cmdWork, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
    print(f"creado /home/{departamento}/work")

    # Enlace a comun
    cmdComun = ["ln", "-s", "/home/comun", f"{homeDir}/comun"]
    subprocess.run(cmdComun, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
    print("creado /home/comun")

    # Si es jefe, enlace a comunJefes
    if esJefe:
        cmdJefes = ["ln", "-s", "/home/comun/comunJefes", f"{homeDir}/comunJefes"]
        subprocess.run(cmdJefes, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
        print("creado /home/comun/comunJefes")


# Crea un usuario en el sistema con las características especificadas.
def crearUsuario(usuario, departamento, esJefe, clave):
    claveCifrada = md5_crypt.hash(clave)

    homeDir = "/home/" + departamento + "/" + usuario

    gecos = usuario + "," + departamento

    grupoSecundario = "jefes" if esJefe else "empleados"

    # Muestro la información de usuario para después poder consultarla
    print("Usuario creado satisfactoriamente")
    print(f"user:  {usuario}")
    print(f"dep:   {departamento}")
    print(f"clave: {clave}")
    print(f"home:  {homeDir}")
    print(f"gecko: {gecos}")
    print(f"grupo: {grupoSecundario}")

    # Añado al usuario
    cmd = [
        "useradd",
        "-d", homeDir,           # Directorio home
        "-g", departamento,      # Grupo primario
        "-G", grupoSecundario,   # Grupo secundario
        "-c", gecos,             # GECOS
        "-s", "/bin/bash",       # Shell
        "-p", claveCifrada,      # Contraseña cifrada
        usuario
    ]

    try:
        subprocess.run(cmd, check=True, stdout=subprocess.PIPE, stderr=subprocess.PIPE)
    except subprocess.CalledProcessError as e:
        error_msg = e.stderr.decode().strip()
        print(f"\nError al crear el usuario {usuario}")
        if error_msg:
            print(error_msg)
        print()
        sys.exit(1)

    # Creo el directorio home con los permisos correctos
    subprocess.run(["mkdir", "-p", homeDir], stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
    
    # Cambio el propietario: usuario:departamento
    subprocess.run(["chown", f"{usuario}:{departamento}", homeDir], stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
    
    # Establezco permisos 755 (drwxr-xr-x)
    subprocess.run(["chmod", "755", homeDir], stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)

    # Configuro cuando caduca la contraseña 
    cmdChage = ["chage", "-M", "30", "-W", "10", usuario]
    try:
        subprocess.run(cmdChage, check=True, stdout=subprocess.PIPE, stderr=subprocess.PIPE)
        print("opciones de la contrasena puestas correctamente")
    except subprocess.CalledProcessError as e:
        print(f"Error al configurar caducidad: {e.stderr.decode()}")

    # Creo los enlaces simbólicos 
    crearEnlacesSimbolicos(usuario, departamento, esJefe, homeDir)

    print()


# Parser personalizado para manejar errores con un formato específico
class CustomArgumentParser(argparse.ArgumentParser):
    
    # Sobreescribo el método para tener este formato parecido al del vídeo
    def error(self, message):
        sys.stderr.write(f'usage: {self.prog} [-h] [-u U] [-d D] [-p P] [-j | -e]\n')
        sys.stderr.write(f'{self.prog}: error: {message}\n\n')
        sys.exit(2)


def main():
    # Creo el parser personalozado
    parser = CustomArgumentParser(
        prog='usuarios.py',
        description='Crea usuarios',
        usage='%(prog)s [-h] [-u U] [-d D] [-p P] [-j | -e]',
        add_help=False
    )

    # Añado los argumentos al parser 
    parser.add_argument('-h', '--help', action='store_true', help='show this help message and exit')
    
    parser.add_argument('-u', metavar='U', dest='usuario', help='usuario')
    parser.add_argument('-d', metavar='D', dest='departamento', help='departamento')
    parser.add_argument('-p', metavar='P', dest='password', help='clave')

    # Con esto aseguro que no marque ambas opociones 
    rol = parser.add_mutually_exclusive_group()
    rol.add_argument('-j', dest='jefe', action='store_true', help='jefe')
    rol.add_argument('-e', dest='empleado', action='store_true', help='empleado')

    # Parsao los argumentos 
    args = parser.parse_args()


    if args.help:
        print("usage: usuarios.py [-h] [-u U] [-d D] [-p P] [-j | -e]")
        print()
        print("Crea usuarios")
        print()
        print("options:")
        print("  -h, --help  show this help message and exit")
        print("  -u U        usuario")
        print("  -d D        departamento")
        print("  -p P        clave")
        print("  -j          jefe")
        print("  -e          empleado")
        sys.exit(0)

    usuario = args.usuario
    departamento = args.departamento
    esJefe = args.jefe
    clave = args.password

    # Validaciones 
    if not usuario or not departamento:
        print("Error. No se ha indicado usuario y/o departamento")
        print("usage: usuarios.py [-h] [-u U] [-d D] [-p P] [-j | -e]")
        print()
        sys.exit(1)

    if usuarioExiste(usuario):
        print(f"Error. El usuario {usuario} existe")
        print()
        sys.exit(1)

    if departamento not in departamentos:
        print(f"Error al crear el usuario {usuario}")
        print(f"El departamento '{departamento}' no es válido")
        print(f"Los departamentos válidos son: {', '.join(departamentos)}")
        print()  
        sys.exit(1)

    if not grupoExiste(departamento):
        print(f"Error al crear el usuario {usuario}")
        print(f"El grupo '{departamento}' no existe en el sistema")
        print()
        sys.exit(1)

    # Genero la contraseña en caso de que no se especificase 
    if clave is None:
        clave = generarPasswordAleatoria()

    # Creo el usuario
    crearUsuario(usuario, departamento, esJefe, clave)

if __name__ == "__main__":
    main()
