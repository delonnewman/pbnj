(ns pbnj.routing
  (:refer-clojure :exclude [get])
  (:require [pbnj.paths :as path :refer [path]]))

(defn route
  [path
   & {:keys [name to via formats]
      :or {via #{:get} formats #{:html}}
      :as options}]
  "Build a route map from a path and the required key :to,
   and the optional keys :name, :via and :formats.

   Keys:
    - :to (required) the routed path
    - :name (optional)
    - :via (optional) a keyword or a set of keywords that
        represent HTTP methods (e.g. :get, :post, :put, :delete, ...)
        the default value is #{:get}
    - :formats (optional) a keyword or a set of keywords that
        represent data formats the default value is #{:html}

   Examples:

   (route \"/\" :to #path \"welcome#index\")
   (route \"/\" :to #path \"welcome#index\" :name \"root\")"
  (let [base
        #:route{:path path
                :methods (if (set? via) via (set [via]))
                :formats (if (set? formats) formats (set [formats]))}
        base (if name (assoc base :route/name name) base)]
    (if-let [src to]
      (assoc base :route/src src)
      (throw (ex-info "invalid route :to is required" (assoc options :path path))))))

(comment
  (macroexpand '(router-form :get))
  (route "/" :via #{:get} :to #path "welcome#index" :name "hey")

  (route "/" :to #path "welcom#index")
  )

(defn route? [r]
  "Return true if r is a map that contains
   keys :route/path, :route/src, :route/methods and :route/formats"
  (and
   (map? r)
   (contains? r :route/path)
   (contains? r :route/src)
   (contains? r :route/methods)
   (contains? r :route/formats)))

(defn routes
  ([r] (if (route? r) (list r) r))
  ([r & rs]
   (if (route? r)
     (conj rs r)
     (concat r rs))))

(defn resources
  ([key]
   (let [plural (name key) singular plural]
     (routes
      (route
       (str "/" plural)
       :via #{:get}
       :to (path plural "list")
       :name plural)
      (route
       (str "/" plural "/new")
       :via #{:get}
       :to (path plural "new")
       :name (str "new_" singular))
      (route
       (str "/" plural)
       :via #{:post}
       :to (path plural "create")
       :name plural)
      (route
       (str "/" plural "/:id")
       :via #{:get}
       :to (path plural "show")
       :name (str "new_" singular))
      (route
       (str "/" plural "/:id/edit")
       :via #{:get}
       :to (path plural "edit")
       :name (str "edit_" singular))
      (route
       (str "/" plural "/:id")
       :to (path plural "edit")
       :name (str "update_" singular)
       :via #{:post :put})
      (route
       (str "/" plural "/:id")
       :via #{:delete}
       :to (path plural "remove")
       :name (str "delete_" singular)))))
   ([key & keys]
    (apply
     routes
     (resources key)
     (mapcat resources keys))))


(comment
  (resources :photos :recordings)

  (routes
   (resources :photos)
   (resources :recordings)
   )

  (routes
   (route "/" :name "root" :to #path "welcome#index")
   (route "/" :name "root" :to #path "welcome#index" :via #{:post})
   )

  (mapcat resources [:photos :recordings])

  (let [r (route "/" :name "root" :to #pbnj/path "welcome#index")]
    (route? r))

   (routes
    (route "/" :name "root" :to #pbnj/path "welcome#index")
    (route "/entities" :name "entities" :to #pbnj/path "entities#list")
    (route "/entities/:entity_id" :name "entities" :to #pbnj/path "entities#show")
    (route "/entities/:entity_id" :name "entities" :to #pbnj/path "entities#update" :via :post))

  (routes
   (routes
    (route "/" :to #path "images#show")
    (route "/" :to #path "images#show")))
  )
