import MetadataPage from '../components/MetadataPage'

import {
  getAuthors,
  createAuthor,
  updateAuthor,
  deleteAuthor,
} from '../services/authorService'

const config = {
  title: 'Authors',
  label: 'Author',
  singular: 'author',
  plural: 'authors',

  description:
    'Browse and maintain author information.',

  textField: 'biography',
  textLabel: 'Biography',

  nameMax: 150,
  textMax: 2000,

  deleteRoles: ['ADMIN'],

  getItems: getAuthors,
  createItem: createAuthor,
  updateItem: updateAuthor,
  deleteItem: deleteAuthor,
}

function AuthorsPage() {
  return <MetadataPage config={config} />
}

export default AuthorsPage