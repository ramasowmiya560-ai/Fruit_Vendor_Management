import { useEffect, useState } from "react";
import api, { getErrorMessage } from "../api/axios.js";
import FruitForm from "../components/FruitForm.jsx";
import FruitImage from "../components/FruitImage.jsx";
import SearchFilter from "../components/SearchFilter.jsx";
import { kg, money } from "../constants.js";

export default function Fruits() {
  const [fruits, setFruits] = useState([]);
  const [filters, setFilters] = useState({ search: "", category: "" });
  const [showForm, setShowForm] = useState(false);
  const [editingFruit, setEditingFruit] = useState(null);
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

  // Reload whenever the search/filter changes
  useEffect(() => {
    loadFruits();
  }, [filters]);

  // Add OR update, depending on edit mode. Returns true when it worked.
  const saveFruit = async (data) => {
    setError("");
    try {
      if (editingFruit) {
        await api.put(`/fruits/${editingFruit.id}`, data);
      } else {
        await api.post("/fruits", data);
      }
      setShowForm(false);
      setEditingFruit(null);
      loadFruits();
      return true;
    } catch (err) {
      setError(getErrorMessage(err));
      return false;
    }
  };

  const deleteFruit = async (id) => {
    if (!window.confirm("Delete this fruit?")) return;
    setError("");
    try {
      await api.delete(`/fruits/${id}`);
      loadFruits();
    } catch (err) {
      setError(getErrorMessage(err));
    }
  };

  const openAdd = () => { setEditingFruit(null); setShowForm(true); };
  const openEdit = (fruit) => { setEditingFruit(fruit); setShowForm(true); window.scrollTo({ top: 0, behavior: "smooth" }); };
  const closeForm = () => { setShowForm(false); setEditingFruit(null); };

  return (
    <div>
      <div className="page-head">
        <h2>Fruits</h2>
        {!showForm && <button className="btn" onClick={openAdd}>+ Add Fruit</button>}
      </div>
      {error && <p className="error">{error}</p>}

      {showForm && <FruitForm onSubmit={saveFruit} editingFruit={editingFruit} onCancel={closeForm} />}
      <SearchFilter filters={filters} setFilters={setFilters} />

      {fruits.length === 0 && <div className="card"><p className="hint">No fruits found.</p></div>}
      <div className="fruit-grid">
        {fruits.map((f) => (
          <div className="card fruit-card" key={f.id}>
            <FruitImage fruit={f} />
            <h3>{f.name}</h3>
            <span className="tag">{f.category}</span>
            <p className="price">{money(f.pricePerKg)} / kg</p>
            <p>Stock: <strong>{kg(f.quantityKg)}</strong> {f.lowStock && <span className="badge badge-low">Low stock</span>}</p>
            {f.description && <p className="hint">{f.description}</p>}
            <div className="btn-row">
              <button className="btn btn-small" onClick={() => openEdit(f)}>Edit</button>
              <button className="btn btn-small btn-danger" onClick={() => deleteFruit(f.id)}>Delete</button>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
