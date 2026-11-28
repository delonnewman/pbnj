(ns site
  (:require [pbnj.site :as s]
            [pbnj.routing :as r]
            [pbnj.util :as util]))

(def site
  (->
   (s/create-basis :dir (util/current-dir))
   (assoc
    :site/routes
    (r/routes
     (r/route "/" :to #path "contacts#new" :via :get)
     (r/route "/" :to #path "contacts#create" :via :post)))))

(defn build [& _]
  (s/build site))

(comment
  *file*
  site
  (build)
  )
