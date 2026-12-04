import { useEffect, useState } from "react";
import api, { getErrorMessage } from "../api/axios.js";
import OrderForm from "../components/OrderForm.jsx";
import { money, kg } from "../constants.js";

const STATUSES = ["PENDING", "CONFIRMED", "CANCELLED"];

export default function Orders() {
  const [orders, setOrders] = useState([]);
  const [fruits, setFruits] = useState([]);
  const [status, setStatus] = useState("");
  const [showForm, setShowForm] = useState(false);
  const [editingOrder, setEditingOrder] = useState(null);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  const loadOrders = async () => {
    try {
      const res = await api.get("/orders", { params: status ? { status } : {} });
      setOrders(res.data);
    } catch (err) {
      setError(getErrorMessage(err));
    }
  };

  const loadFruits = async () => {
    try {
      const res = await api.get("/fruits");
      setFruits(res.data);
    } catch (err) {
      setError(getErrorMessage(err));
    }
  };

  useEffect(() => { loadOrders(); }, [status]);
  useEffect(() => { loadFruits(); }, []);

  // Create OR update, depending on edit mode. Returns true when it worked.
  const saveOrder = async (data) => {
    setError(""); setMessage("");
    try {
      if (editingOrder) {
        await api.put(`/orders/${editingOrder.id}`, data);
        setMessage("Order updated.");
      } else {
        await api.post("/orders", data);
        setMessage("Order created (PENDING). Confirm it to reduce the stock.");
      }
      closeForm();
      loadOrders();
      return true;
    } catch (err) {
      setError(getErrorMessage(err));
      return false;
    }
  };

  // Confirm or cancel an order, then reload both lists (stock may have changed)
  const changeStatus = async (order, action) => {
    if (action === "cancel" && !window.confirm(`Cancel order #${order.id}?`)) return;
    setError(""); setMessage("");
    try {
      await api.put(`/orders/${order.id}/${action}`);
      setMessage(`Order #${order.id} ${action === "confirm" ? "confirmed" : "cancelled"}.`);
      loadOrders();
      loadFruits();
    } catch (err) {
      setError(getErrorMessage(err));
    }
  };

  const openNew = () => { setEditingOrder(null); setShowForm(true); };
  const openEdit = (order) => { setEditingOrder(order); setShowForm(true); window.scrollTo({ top: 0, behavior: "smooth" }); };
  const closeForm = () => { setShowForm(false); setEditingOrder(null); };

  return (
    <div>
      <div className="page-head">
        <h2>Orders</h2>
        {!showForm && <button className="btn" onClick={openNew}>+ New Order</button>}
      </div>
      {message && <p className="success">{message}</p>}
      {error && <p className="error">{error}</p>}

      {showForm && <OrderForm fruits={fruits} onSubmit={saveOrder} editingOrder={editingOrder} onCancel={closeForm} />}

      <div className="card filters">
        <div>
          <label>Filter by status</label>
          <select value={status} onChange={(e) => setStatus(e.target.value)}>
            <option value="">All</option>
            {STATUSES.map((s) => <option key={s} value={s}>{s}</option>)}
          </select>
        </div>
      </div>

      {orders.length === 0 && <div className="card"><p className="hint">No orders found.</p></div>}
      {orders.map((o) => (
        <div className="card order-card" key={o.id}>
          <div className="order-head">
            <div>
              <strong>Order #{o.id}</strong> - {o.customerName}
              {o.customerPhone && <span className="hint"> ({o.customerPhone})</span>}
              <div className="hint">{new Date(o.orderDate).toLocaleString()}</div>
            </div>
            <div className="order-right">
              <span className={`badge status-${o.status}`}>{o.status}</span>
              <h3>{money(o.totalAmount)}</h3>
            </div>
          </div>
          <ul className="order-items">
            {o.items.map((i, idx) => (
              <li key={idx}>{i.fruitName} - {kg(i.quantityKg)} x {money(i.pricePerKg)} = <strong>{money(i.subtotal)}</strong></li>
            ))}
          </ul>
          <div className="btn-row">
            {o.status === "PENDING" && (
              <>
                <button className="btn btn-small" onClick={() => changeStatus(o, "confirm")}>Confirm</button>
                <button className="btn btn-small btn-outline" onClick={() => openEdit(o)}>Edit</button>
              </>
            )}
            {o.status !== "CANCELLED" && (
              <button className="btn btn-small btn-danger" onClick={() => changeStatus(o, "cancel")}>Cancel</button>
            )}
          </div>
        </div>
      ))}
    </div>
  );
}
