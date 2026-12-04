import { useEffect, useState } from "react";
import { CATEGORIES } from "../constants.js";

const emptyForm = { name: "", category: "SEASONAL", pricePerKg: "", quantityKg: "", description: "", imageUrl: "" };

// Used for BOTH adding and editing a fruit
export default function FruitForm({ onSubmit, editingFruit, onCancel }) {
  const [form, setForm] = useState(emptyForm);

  // When "Edit" is clicked, fill the form with that fruit's values
  useEffect(() => {
    if (editingFruit) {
      setForm({
        name: editingFruit.name,
        category: editingFruit.category,
        pricePerKg: editingFruit.pricePerKg,
        quantityKg: editingFruit.quantityKg,
        description: editingFruit.description || "",
        imageUrl: editingFruit.imageUrl || "",
      });
    } else {
      setForm(emptyForm);
    }
  }, [editingFruit]);

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const handleSubmit = async (e) => {
    e.preventDefault();
    const ok = await onSubmit({
      ...form,
      pricePerKg: Number(form.pricePerKg),
      quantityKg: Number(form.quantityKg),
    });
    if (ok) setForm(emptyForm);
  };

  return (
    <form className="card" onSubmit={handleSubmit}>
      <h3>{editingFruit ? "Edit Fruit" : "Add Fruit"}</h3>
      <div className="form-grid">
        <div>
          <label>Fruit name</label>
          <input name="name" value={form.name} onChange={handleChange} required />
        </div>
        <div>
          <label>Category</label>
          <select name="category" value={form.category} onChange={handleChange}>
            {CATEGORIES.map((c) => <option key={c} value={c}>{c}</option>)}
          </select>
        </div>
        <div>
          <label>Price per kg (₹)</label>
          <input type="number" step="0.01" min="0.01" name="pricePerKg" value={form.pricePerKg} onChange={handleChange} required />
        </div>
        <div>
          <label>Available quantity (kg)</label>
          <input type="number" step="0.01" min="0" name="quantityKg" value={form.quantityKg} onChange={handleChange} required />
        </div>
      </div>
      <label>Description (optional)</label>
      <input name="description" value={form.description} onChange={handleChange} />
      <label>Image URL (optional)</label>
      <input name="imageUrl" value={form.imageUrl} onChange={handleChange} placeholder="https://..." />
      <div className="btn-row">
        <button className="btn" type="submit">{editingFruit ? "Update Fruit" : "Add Fruit"}</button>
        <button type="button" className="btn btn-outline" onClick={onCancel}>Cancel</button>
      </div>
    </form>
  );
}
