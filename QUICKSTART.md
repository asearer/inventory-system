# Quick Start Guide

Get the Inventory Management System up and running in under 5 minutes!

## 🚀 Option 1: Docker Compose (Recommended)

The fastest way to get everything running:

### Prerequisites
- Docker and Docker Compose installed
- 8GB+ available RAM
- Ports 3000, 5432, 8000, 8080 available

### Steps

1. **Clone and Start**
   ```bash
   git clone <repository-url>
   cd inventory-system
   docker-compose up -d
   ```

2. **Wait for Services** (2-3 minutes)
   ```bash
   # Check if all services are running
   docker-compose ps
   ```

3. **Access the Application**
   - **Frontend**: http://localhost:3000
   - **API**: http://localhost:8000
   - **Database Admin**: http://localhost:8080
   - **API Docs**: http://localhost:8000/swagger/index.html

4. **Login**
   - Username: `admin`
   - Password: `admin123`

That's it! 🎉

---

## 🔧 Option 2: Manual Setup

If you prefer to run services individually:

### Step 1: Database
```bash
cd database
docker-compose up -d
```

### Step 2: Backend (Go)
```bash
cd backend-go
cp .env.example .env
go mod tidy
go run main.go
```

### Step 3: Frontend
```bash
cd frontend-vue
npm install
npm run dev
```

---

## 🎯 First Steps After Login

1. **Create a Category**
   - Go to Categories → Add Category
   - Name: "Electronics"

2. **Add a Supplier**
   - Go to Suppliers → Add Supplier
   - Name: "Tech Corp"

3. **Add a Location**
   - Go to Locations → Add Location
   - Name: "Main Warehouse"

4. **Create Your First Product**
   - Go to Products → Add Product
   - SKU: "LAPTOP-001"
   - Name: "Business Laptop"
   - Select your category and supplier

5. **Set Initial Inventory**
   - Go to Inventory → Stock Adjustment
   - Select your product and location
   - Set quantity: 50

---

## 📊 Key Features to Try

- **Dashboard**: Overview of your inventory
- **Low Stock Alerts**: Products needing restocking
- **Purchase Orders**: Create orders for suppliers
- **Stock Movements**: Track all inventory changes
- **Search**: Find products quickly
- **Reports**: Inventory summaries and analytics

---

## 🛠 Troubleshooting

### Database Connection Issues
```bash
# Check if database is running
docker-compose logs postgres

# Restart database
docker-compose restart postgres
```

### Backend Not Starting
```bash
# Check Go dependencies
cd backend-go
go mod tidy

# Check environment variables
cat .env
```

### Frontend Issues
```bash
# Clear npm cache and reinstall
cd frontend-vue
rm -rf node_modules package-lock.json
npm install
```

### Port Conflicts
If ports are in use, edit `docker-compose.yml`:
```yaml
ports:
  - "3001:3000"  # Change frontend port
  - "8001:8000"  # Change backend port
```

---

## 🔐 Security Notes

**⚠️ Important for Production:**
- Change default admin password
- Update JWT secret in `.env`
- Use strong database passwords
- Enable HTTPS
- Restrict database access

---

## 📚 Next Steps

- Read the full [README.md](README.md) for detailed documentation
- Check out the [API documentation](http://localhost:8000/swagger/index.html)
- Explore the database schema in pgAdmin
- Set up automated backups
- Configure monitoring (optional)

---

## 💡 Tips

- **Bulk Import**: Use the API to import large datasets
- **Barcode Support**: Products support barcode fields
- **Multi-location**: Track inventory across multiple warehouses
- **Role Management**: Create users with different permission levels
- **Export Data**: Download inventory reports as CSV/Excel

---

## ❓ Need Help?

- Check the [Issues](issues) section for common problems
- Review API documentation for integration
- Database logs are available in pgAdmin
- All services have health checks for monitoring

**Happy Inventory Managing! 📦**