import { useEffect, useState } from "react";
import { loadCatalog } from "./catalog";

export function useCatalog() {
  const [state, setState] = useState({
    loading: true, products: [], categories: [],
  });
  useEffect(() => {
    let alive = true;
    loadCatalog().then((c) => alive && setState({ ...c, loading: false }));
    return () => { alive = false; };
  }, []);
  return state;
}
