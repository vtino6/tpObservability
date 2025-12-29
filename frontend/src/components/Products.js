import React, { useState, useEffect } from 'react';
import { productsAPI } from '../services/api';
import { trace } from '@opentelemetry/api';

function Products() {
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [success, setSuccess] = useState(null);
  const [showForm, setShowForm] = useState(false);
  const [editingProduct, setEditingProduct] = useState(null);
  const [formData, setFormData] = useState({
    id: '',
    name: '',
    price: '',
    expirationDate: '',
  });

  useEffect(() => {
    loadProducts();
  }, []);

  const loadProducts = async () => {
    const tracer = trace.getTracer('user-profiling-frontend', '1.0.0');
    const span = tracer.startSpan('loadProducts', {
      attributes: {
        'component': 'Products',
        'action': 'load_all_products',
      },
    });

    try {
      setLoading(true);
      setError(null);
      const response = await productsAPI.getAll();
      setProducts(response.data || []);
      span.setAttribute('products.count', response.data?.length || 0);
      span.setStatus({ code: 1 }); // OK
    } catch (err) {
      span.setStatus({ code: 2, message: err.message }); // ERROR
      span.recordException(err);
      setError('Failed to load products: ' + (err.response?.data?.message || err.message));
    } finally {
      setLoading(false);
      span.end();
    }
  };

  const handleInputChange = (e) => {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value,
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    const tracer = trace.getTracer('user-profiling-frontend', '1.0.0');
    const isUpdate = !!editingProduct;
    const span = tracer.startSpan(isUpdate ? 'updateProduct' : 'createProduct', {
      attributes: {
        'component': 'Products',
        'action': isUpdate ? 'update_product' : 'create_product',
        'user.interaction': 'form_submit',
        'product.id': parseInt(formData.id),
        'product.name': formData.name,
      },
    });

    try {
      setError(null);
      setSuccess(null);
      const productData = {
        id: parseInt(formData.id),
        name: formData.name,
        price: parseFloat(formData.price),
        expirationDate: formData.expirationDate,
      };

      span.setAttribute('product.price', productData.price);
      span.setAttribute('product.expiration_date', productData.expirationDate);

      if (editingProduct) {
        await productsAPI.update(editingProduct.id, productData);
        setSuccess('Product updated successfully!');
      } else {
        await productsAPI.create(productData);
        setSuccess('Product created successfully!');
      }

      span.setStatus({ code: 1 }); // OK
      setFormData({ id: '', name: '', price: '', expirationDate: '' });
      setShowForm(false);
      setEditingProduct(null);
      loadProducts();
    } catch (err) {
      span.setStatus({ code: 2, message: err.message }); // ERROR
      span.recordException(err);
      setError('Failed to save product: ' + (err.response?.data?.message || err.message));
    } finally {
      span.end();
    }
  };

  const handleEdit = (product) => {
    const tracer = trace.getTracer('user-profiling-frontend', '1.0.0');
    const span = tracer.startSpan('editProduct', {
      attributes: {
        'component': 'Products',
        'action': 'edit_product',
        'user.interaction': 'button_click',
        'product.id': product.id,
        'product.name': product.name,
      },
    });

    setEditingProduct(product);
    setFormData({
      id: product.id.toString(),
      name: product.name,
      price: product.price.toString(),
      expirationDate: product.expirationDate,
    });
    setShowForm(true);
    span.setStatus({ code: 1 }); // OK
    span.end();
  };

  const handleDelete = async (id) => {
    if (!window.confirm('Are you sure you want to delete this product?')) {
      return;
    }

    const tracer = trace.getTracer('user-profiling-frontend', '1.0.0');
    const span = tracer.startSpan('deleteProduct', {
      attributes: {
        'component': 'Products',
        'action': 'delete_product',
        'user.interaction': 'button_click',
        'product.id': id,
      },
    });

    try {
      setError(null);
      await productsAPI.delete(id);
      setSuccess('Product deleted successfully!');
      span.setStatus({ code: 1 }); // OK
      loadProducts();
    } catch (err) {
      span.setStatus({ code: 2, message: err.message }); // ERROR
      span.recordException(err);
      setError('Failed to delete product: ' + (err.response?.data?.message || err.message));
    } finally {
      span.end();
    }
  };

  const handleCancel = () => {
    setShowForm(false);
    setEditingProduct(null);
    setFormData({ id: '', name: '', price: '', expirationDate: '' });
  };

  if (loading) {
    return <div className="loading">Loading products...</div>;
  }

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '20px' }}>
        <h2>Products</h2>
        <button className="button" onClick={() => { setShowForm(true); setEditingProduct(null); }}>
          Add Product
        </button>
      </div>

      {error && <div className="error">{error}</div>}
      {success && <div className="success">{success}</div>}

      {showForm && (
        <form className="form" onSubmit={handleSubmit}>
          <h3>{editingProduct ? 'Edit Product' : 'Create Product'}</h3>
          <div className="form-group">
            <label>Product ID</label>
            <input
              type="number"
              name="id"
              value={formData.id}
              onChange={handleInputChange}
              required
              disabled={!!editingProduct}
            />
          </div>
          <div className="form-group">
            <label>Name</label>
            <input
              type="text"
              name="name"
              value={formData.name}
              onChange={handleInputChange}
              required
            />
          </div>
          <div className="form-group">
            <label>Price</label>
            <input
              type="number"
              step="0.01"
              name="price"
              value={formData.price}
              onChange={handleInputChange}
              required
            />
          </div>
          <div className="form-group">
            <label>Expiration Date (YYYY-MM-DD)</label>
            <input
              type="date"
              name="expirationDate"
              value={formData.expirationDate}
              onChange={handleInputChange}
              required
            />
          </div>
          <div style={{ display: 'flex', gap: '10px' }}>
            <button type="submit" className="button">
              {editingProduct ? 'Update' : 'Create'}
            </button>
            <button type="button" className="button" onClick={handleCancel}>
              Cancel
            </button>
          </div>
        </form>
      )}

      <div>
        <p style={{ marginBottom: '20px' }}>Total Products: {products.length}</p>
        <table className="table">
          <thead>
            <tr>
              <th>ID</th>
              <th>Name</th>
              <th>Price</th>
              <th>Expiration Date</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {products.length === 0 ? (
              <tr>
                <td colSpan="5" style={{ textAlign: 'center', padding: '40px' }}>
                  No products found. Click "Add Product" to create one.
                </td>
              </tr>
            ) : (
              products.map((product) => (
                <tr key={product.id}>
                  <td>{product.id}</td>
                  <td>{product.name}</td>
                  <td>${product.price.toFixed(2)}</td>
                  <td>{product.expirationDate}</td>
                  <td>
                    <div style={{ display: 'flex', gap: '10px' }}>
                      <button
                        className="button"
                        onClick={() => handleEdit(product)}
                        style={{ padding: '8px 16px', fontSize: '14px' }}
                      >
                        Edit
                      </button>
                      <button
                        className="button button-danger"
                        onClick={() => handleDelete(product.id)}
                        style={{ padding: '8px 16px', fontSize: '14px' }}
                      >
                        Delete
                      </button>
                    </div>
                  </td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
}

export default Products;

