import { useEffect, useState } from "react";
import { money } from "../constants.js";

const emptyItem = { fruitId: "", quantityKg: "" };

// Used for BOTH creating and editing an order. "fruits" is the list to choose from.
export default function OrderForm({ fruits, onSubmit, editingOrder, onCancel }) {
  const [customerName, setCustomerName] = useState("");
  const [customerPhone, setCustomerPhone] = useState("");
  const [items, setItems] = useState([{ ...emptyItem }]);

  // When "Edit" is clicked, fill the form with that order
  useEffect(() => {
    if (editingOrder) {
      setCustomerName(editingOrder.customerName);
      setCustomerPhone(editingOrder.customerPhone || "");
      setItems(editingOrder.items.map((i) => ({ fruitId: String(i.fruitId), quantityKg: i.quantityKg })));
    } else {
      reset();
    }
  }, [editingOrder]);

  const reset = () => {
    setCustomerName(""); setCustomerPhone(""); setItems([{ ...emptyItem }]);
  };

  const changeItem = (index, field, value) => {
    setItems(items.map((it, i) => (i === index ? { ...it, [field]: value } : it)));
  };
  const addRow = () => setItems([...items, { ...emptyItem }]);
  const removeRow = (index) => setItems(items.filter((_, i) => i !== index));

  // Estimated total shown while the user fills the form (the backend calculates the real total)
  const estimatedTotal = items.reduce((sum, it) => {
    const fruit = fruits.find((f) => String(f.id) === String(it.fruitId));
    return sum + (fruit ? Number(fruit.pricePerKg) * Number(it.quantityKg || 0) : 0);
  }, 0);

  const handleSubmit = async (e) => {
    e.preventDefault();
    const ok = await onSubmit({
      customerName,
      customerPhone,
      items: items.map((it) => ({ fruitId: Number(it.fruitId), quantityKg: Number(it.quantityKg) })),
    });
    if (ok) reset();
  };

  return (
    <form className="card" onSubmit={handleSubmit}>
      <h3>{editingOrder ? `Edit Order #${editingOrder.id}` : "New Order"}</h3>
      <div className="form-grid">
        <div>
          <label>Customer name</label>
          <input value={customerName} onChange={(e) => setCustomerName(e.target.value)} required />
        </div>
        <div>
          <label>Phone (optional)</label>
          <input value={customerPhone} onChange={(e) => setCustomerPhone(e.target.value)} />
        </div>
      </div>

      <label>Fruits</label>
      {items.map((it, index) => (
        <div className="item-row" key={index}>
          <select value={it.fruitId} onChange={(e) => changeItem(index, "fruitId", e.target.value)} required>
            <option value="">Select fruit</option>
            {fruits.map((f) => (
              <option key={f.id} value={f.id}>{f.name} ({money(f.pricePerKg)}/kg, {Number(f.quantityKg)} kg left)</option>
            ))}
          </select>
          <input type="number" step="0.01" min="0.01" placeholder="kg" value={it.quantityKg}
                 onChange={(e) => changeItem(index, "quantityKg", e.target.value)} required />
          {items.length > 1 && (
            <button type="button" className="btn btn-small btn-danger" onClick={() => removeRow(index)}>X</button>
          )}
        </div>
      ))}
      <button type="button" className="btn btn-small btn-outline" onClick={addRow}>+ Add another fruit</button>

      <p className="estimate">Estimated total: <strong>{money(estimatedTotal)}</strong></p>
      <div className="btn-row">
        <button className="btn" type="submit">{editingOrder ? "Update Order" : "Create Order"}</button>
        <button type="button" className="btn btn-outline" onClick={onCancel}>Cancel</button>
      </div>
    </form>
  );
}
