import { CatalogoItem } from '../types';

interface Props {
  data: CatalogoItem[];
  onDelete: (id: string | number) => void;
}

/**
 * Componente de tabla genérica para mostrar y gestionar elementos del catálogo (especialidades, etc.).
 */
export const CatalogoTabla = ({ data, onDelete }: Props) => {
  return (
    <table className="w-full mt-4 border-collapse">
      <thead>
        <tr className="border-b text-left">
          <th className="p-2">Nombre</th>
          <th className="p-2">Descripción</th>
          <th className="p-2">Acciones</th>
        </tr>
      </thead>
      <tbody>
        {data.map((item) => (
          <tr key={item.id} className="border-b">
            <td className="p-2">{item.nombre}</td>
            <td className="p-2">{item.descripcion}</td>
            <td className="p-2">
              <button className="text-blue-600 mr-4">Editar</button>
              <button 
                onClick={() => onDelete(item.id)} 
                className="text-red-600"
              >
                Eliminar
              </button>
            </td>
          </tr>
        ))}
      </tbody>
    </table>
  );
};