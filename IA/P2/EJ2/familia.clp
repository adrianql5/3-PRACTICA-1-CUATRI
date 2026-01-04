; Copyright (c) 2025 Adrián Quiroga Linares Lectura y referencia permitidas; reutilización y plagio prohibidos

(deftemplate Persona
  (field Nombre)
  (field Sexo)
)

(defrule hermanos
  (Padre ?padre ?hijoX)
  (Padre ?padre ?hijoY&~?hijoX)
  (Madre ?madre ?hijoX)
  (Madre ?madre ?hijoY)
  (Persona (Nombre ?hijoY) (Sexo ?S))
  =>
  (if(eq ?S Hombre)
      then (assert (Hermano ?hijoX ?hijoY))
      else (assert (Hermana ?hijoX ?hijoY))
  )
)


(defrule tios
  (or
    (and
      (Padre ?p ?hijo)
      (or (Hermano ?p ?tio&~?p) (Hermana ?p ?tio&~?p))
      (Persona (Nombre ?tio) (Sexo ?S)))
    (and
      (Madre ?m ?hijo)
      (or (Hermano ?m ?tio&~?m) (Hermana ?m ?tio&~?m))
      (Persona (Nombre ?tio) (Sexo ?S)))
  )
  =>
  (if (eq ?S Hombre)
    then (assert (Tio ?tio ?hijo))
    else (assert (Tia ?tio ?hijo))
  )
)

(defrule sobrinos
  (or(Tio ?tio ?sobrino)(Tia ?tio ?sobrino))
  (Persona (Nombre ?sobrino)(Sexo ?S))
  =>
  (if (eq ?S Hombre)
      then (assert (Sobrino ?sobrino ?tio))
      else (assert (Sobrina ?sobrino ?tio))
  )
)

(defrule primos
  (or(Sobrino ?sobrino ?tio)(Sobrina ?sobrino ?tio))
  (or(Padre ?tio ?primo)(Madre ?tio ?primo))
  (Persona (Nombre ?primo)(Sexo ?S))
  =>
  (if(eq ?S Hombre)
    then(assert (Primo ?primo ?sobrino)) 
    else (assert (Prima ?primo ?sobrino))
  )
)


(defrule abuelos
  (or (Padre ?padre ?hijo)(Madre ?padre ?hijo))
  (or (Padre ?abuelo ?padre)(Madre ?abuelo ?padre))
  (Persona (Nombre ?abuelo) (Sexo ?S))
  =>
  (if (eq ?S Hombre)
      then (assert(Abuelo ?abuelo ?hijo))
      else (assert(Abuela ?abuelo ?hijo))
  )
)


