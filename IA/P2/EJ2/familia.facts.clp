; Copyright (c) 2025 Adrián Quiroga Linares Lectura y referencia permitidas; reutilización y plagio prohibidos

;(batch "familia.bat")

(deffacts hechos

  ;personas 2.3
  (Persona (Nombre Isabel)(Sexo Mujer))
  (Persona (Nombre Felipe)(Sexo Hombre))
  (Persona (Nombre Carlos)(Sexo Hombre))
  (Persona (Nombre Ana)(Sexo Mujer))
  (Persona (Nombre Andres)(Sexo Hombre))
  (Persona (Nombre Eduardo)(Sexo Hombre))
  (Persona (Nombre Guillermo)(Sexo Hombre))
  (Persona (Nombre Jorge)(Sexo Hombre))
  (Persona (Nombre Carlota)(Sexo Mujer))
  (Persona (Nombre Luis)(Sexo Hombre))
  (Persona (Nombre Enrique)(Sexo Hombre))
  (Persona (Nombre Archie)(Sexo Hombre))
  (Persona (Nombre Lillibet)(Sexo Mujer))
  
  ;personas apartado 2.4
  (Persona (Nombre Camilla)(Sexo Mujer))
  (Persona (Nombre Diana)(Sexo Mujer))
  (Persona (Nombre Timothy)(Sexo Hombre))
  (Persona (Nombre Mark)(Sexo Hombre))
  (Persona (Nombre Sarah)(Sexo Mujer))
  (Persona (Nombre Sofia)(Sexo Mujer))

  (Persona (Nombre Meghan)(Sexo Mujer))
  (Madre Meghan Archie)
  (Madre Meghan Lillibet)

  ;padres 2.3
  (Madre Isabel Carlos)
  (Madre Isabel Ana)
  (Madre Isabel Andres)
  (Madre Isabel Eduardo)
  (Padre Felipe Carlos) 
  (Padre Felipe Ana) 
  (Padre Felipe Andres) 
  (Padre Felipe Eduardo) 

  (Padre Carlos Guillermo)
  (Padre Carlos Enrique)
  
  (Padre Guillermo Jorge)
  (Padre Guillermo Carlota)
  (Padre Guillermo Luis)

  (Padre Enrique Archie)
  (Padre Enrique Lillibet)

  ;padres 2.4
  (Madre Diana Guillermo)
  (Madre Diana Enrique)
)
