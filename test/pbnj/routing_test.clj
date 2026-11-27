(ns pbnj.routing-test
  (:require [pbnj.routing :as r]
            [clojure.test :refer :all]))

(deftest route-test
  (testing "required arguments"
    (let [path "/"
          res #path "welcome#index"
          subject (r/route path :to res)]
      (is (= path (subject :route/path)))
      (is (= res (subject :route/resource)))
      (is (= #{:get} (subject :route/methods)))
      (is (= #{:html} (subject :route/formats)))))
  (testing ":formats set"
    (let [fmts #{:html :json}
          subject (r/route "/" :to #path "welcome#index" :formats fmts)]
      (is (= fmts (-> subject :route/formats)))))
  (testing ":formats keyword"
    (let [fmt :json
          subject (r/route "/" :to #path "welcome#index" :formats fmt)]
      (is (= #{fmt} (-> subject :route/formats)))))
  (testing ":methods set"
    (let [methods #{:get :post}
          subject (r/route "/" :to #path "welcome#index" :via methods)]
      (is (= methods (-> subject :route/methods)))))
  (testing ":methods keyword"
    (let [method :put
          subject (r/route "/" :to #path "welcome#index" :via method)]
      (is (= #{method} (-> subject :route/methods))))))
