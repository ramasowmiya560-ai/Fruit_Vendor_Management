import { useEffect, useState } from "react";
import api, { getErrorMessage } from "../api/axios.js";
import FruitImage from "../components/FruitImage.jsx";
import SearchFilter from "../components/SearchFilter.jsx";
import { kg } from "../constants.js";

export default function Inventory() {
  const [fruits, setFruits] = useState([]);
  const [filters, setFilters] = useState({ search: "", category: "" });
  const [newStock, setNewStock] = useState({});   // fruit id -> value typed in the box
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  const loadFruits = async () => {
    try {
      const params = {};
      if (filters.search) params.search = filters.search;
      if (filters.category) params.category = filters.category;
      const res = await api.get("/fruits", { params });
      setFruits(res.data);
    } catch (err) {
      setError(getErrorMessage(err));
    }
  };

  useEffect(() => {
    loadFruits();
  }, [filters]);

  const updateStock = async (fruit) => {
    const value = newStock[fruit.id];
    if (value === undefined || value === "") return;
    setError(""); setMessage("");
    try {
      await api.patch(`/fruits/${fruit.id}/stock`, { quantityKg: Number(value) });
      setNewStock({ ...newStock, [fruit.id]: "" });
      setMessage(`Stock of ${fruit.name} updated.`);
      loadFruits();
    } catch (err) {
      setError(getErrorMessage(err));
    }
  };

  const lowStockCount = fruits.filter((f) => f.lowStock).length;

  return (
    <div>
      <h2>Inventory</h2>
      {lowStockCount > 0 && (
        <p className="warning">⚠️ {lowStockCount} fruit(s) are running low on stock (10 kg or less).</p>
      )}
      {message && <p className="success">{message}</p>}
      {error && <p className="error">{error}</p>}

      <SearchFilter filters={filters} setFilters={setFilters} />

      <div className="card table-wrap">
        <table>
          <thead>
            <tr><th>Fruit</th><th>Category</th><th>Stock</th><th>Status</th><th>Set new stock (kg)</th></tr>
          </thead>
          <tbody>
            {fruits.map((f) => (
              <tr key={f.id}>
                <td>
                  <div className="row-left"><FruitImage fruit={f} size="small" /><strong>{f.name}</strong></div>
                </td>
                <td>{f.category}</td>
                <td>{kg(f.quantityKg)}</td>
                <td>
                  {Number(f.quantityKg) === 0
                    ? <span className="badge badge-out">Out of stock</span>
                    : f.lowStock
                      ? <span className="badge badge-low">Low stock</span>
                      : <span className="badge badge-ok">In stock</span>}
                </td>
                <td>
                  <div className="stock-edit">
                    <input type="number" min="0" step="0.01" value={newStock[f.id] ?? ""}
                           onChange={(e) => setNewStock({ ...newStock, [f.id]: e.target.value })} />
                    <button className="btn btn-small" onClick={() => updateStock(f)}>Update</button>
                  </div>
                </td>
              </tr>
            ))}
            {fruits.length === 0 && <tr><td colSpan="5" className="hint">No fruits found.</td></tr>}
          </tbody>
        </table>
      </div>
    </div>
  );
}
