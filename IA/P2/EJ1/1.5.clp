; Copyright (c) 2025 Adrián Quiroga Linares Lectura y referencia permitidas; reutilización y plagio prohibidos

(defrule regla-tipo-agente
   =>
   (printout t "Que tipo de agente es (vehiculo/peaton)? ")
   (assert (tipo-agente (read)))
)

(defrule regla-semaforo-vehiculo
   (tipo-agente vehiculo)
   =>
   (printout t "Como esta el semaforo para vehiculos (verde/rojo/ambar/intermitente)? ")
   (assert (semaforo (read)))
)

(defrule regla-semaforo-peaton
   (tipo-agente peaton)
   =>
   (printout t "Como esta el semaforo para peatones (verde/rojo/ambar/intermitente)? ")
   (assert (semaforo (read)))
)

(defrule agente-puede-pasar
   (tipo-agente ?tipo)
   (semaforo verde)
   =>
   (printout t "El agente " ?tipo " puede pasar" crlf)
)

(defrule debe-esperar
   (tipo-agente ?tipo)
   (semaforo rojo)
   =>
   (printout t "El agente " ?tipo " debe esperar" crlf)
)

(defrule con-cuidado
   (tipo-agente ?tipo)
   (semaforo ambar | intermitente)
   =>
   (printout t "El agente " ?tipo " debe pasar con cuidado" crlf)
)
