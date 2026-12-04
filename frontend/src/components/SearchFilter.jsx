import { CATEGORIES } from "../constants.js";

// Search box + category dropdown, shared by the Fruits and Inventory pages
export default function SearchFilter({ filters, setFilters }) {
  return (
    <div className="card filters">
      <div>
        <label>Search by name</label>
        <input value={filters.search} placeholder="e.g. mango"
               onChange={(e) => setFilters({ ...filters, search: e.target.value })} />
      </div>
      <div>
        <label>Category</label>
        <select value={filters.category} onChange={(e) => setFilters({ ...filters, category: e.target.value })}>
          <option value="">All</option>
          {CATEGORIES.map((c) => <option key={c} value={c}>{c}</option>)}
        </select>
      </div>
      <button className="btn btn-outline" onClick={() => setFilters({ search: "", category: "" })}>Clear</button>
    </div>
  );
}
