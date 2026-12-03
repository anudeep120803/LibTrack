import MetadataPage from '../components/MetadataPage'

import {
  getCategories,
  createCategory,
  updateCategory,
  deleteCategory,
} from '../services/categoryService'

const config = {
  title: 'Categories',
  label: 'Category',
  singular: 'category',
  plural: 'categories',

  description:
    'Organize the library catalog into subject categories.',

  textField: 'description',
  textLabel: 'Description',

  nameMax: 100,
  textMax: 500,

  deleteRoles: ['ADMIN'],

  getItems: getCategories,
  createItem: createCategory,
  updateItem: updateCategory,
  deleteItem: deleteCategory,
}

function CategoriesPage() {
  return <MetadataPage config={config} />
}

export default CategoriesPage