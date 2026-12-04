import { useEffect, useState } from "react";
import api, { getErrorMessage } from "../api/axios.js";
import FruitImage from "../components/FruitImage.jsx";
import { kg, money } from "../constants.js";

export default function Dashboard() {
  const [data, setData] = useState(null);
  const [error, setError] = useState("");

  useEffect(() => {
    api.get("/dashboard")
      .then((res) => setData(res.data))
      .catch((err) => setError(getErrorMessage(err)));
  }, []);

  if (error) return <p className="error">{error}</p>;
  if (!data) return <p>Loading...</p>;

  return (
    <div>
      <h2>Dashboard</h2>
      <div className="stats">
        <div className="card stat"><p>Total Fruits</p><h3>{data.totalFruits}</h3></div>
        <div className="card stat"><p>Total Stock</p><h3>{kg(data.totalStockKg)}</h3></div>
        <div className="card stat"><p>Orders</p><h3>{data.totalOrders}</h3></div>
        <div className="card stat"><p>Sales (confirmed)</p><h3>{money(data.salesTotal)}</h3></div>
      </div>

      <div className="card">
        <h3>⚠️ Low Stock Items</h3>
        {data.lowStockFruits.length === 0 && <p className="hint">All fruits are well stocked.</p>}
        {data.lowStockFruits.map((f) => (
          <div className="row-item" key={f.id}>
            <div className="row-left">
              <FruitImage fruit={f} size="small" />
              <div>
                <strong>{f.name}</strong>
                <div className="hint">{f.category}</div>
              </div>
            </div>
            <span className="badge badge-low">{kg(f.quantityKg)} left</span>
          </div>
        ))}
      </div>
    </div>
  );
}
